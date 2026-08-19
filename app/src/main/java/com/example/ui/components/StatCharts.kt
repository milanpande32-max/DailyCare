package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.DailyStat

@Composable
fun SimpleBarChart(
    title: String,
    subtitle: String,
    data: List<DailyStat>,
    valueExtractor: (DailyStat) -> Float,
    unit: String,
    barColor: Color,
    targetValue: Float? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE0E3E1)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF002020)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF3F4948)
            )

            Spacer(modifier = Modifier.height(18.dp))

            val values = data.map { valueExtractor(it) }
            val rawMax = (values.maxOrNull() ?: 1f).coerceAtLeast(targetValue ?: 1f)
            val maxValue = if (rawMax == 0f) 10f else rawMax * 1.15f

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(135.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height - 22.dp.toPx()
                    val barCount = data.size.coerceAtLeast(1)
                    val spacing = width / barCount
                    val barWidth = (spacing * 0.42f).coerceAtMost(24.dp.toPx())

                    // Draw baseline
                    drawLine(
                        color = Color(0xFFEFF1F0),
                        start = Offset(0f, height),
                        end = Offset(width, height),
                        strokeWidth = 1.dp.toPx()
                    )

                    // Draw target line if present
                    if (targetValue != null && targetValue > 0f) {
                        val targetY = height - (targetValue / maxValue * height)
                        drawLine(
                            color = Color(0xFF006A6A).copy(alpha = 0.35f),
                            start = Offset(0f, targetY),
                            end = Offset(width, targetY),
                            strokeWidth = 1.5.dp.toPx()
                        )
                    }

                    // Draw bars
                    data.forEachIndexed { index, stat ->
                        val value = valueExtractor(stat)
                        val barHeight = if (maxValue > 0) (value / maxValue * height).coerceAtMost(height) else 0f
                        val left = index * spacing + (spacing - barWidth) / 2
                        val top = height - barHeight

                        // Bar background slot
                        drawRoundRect(
                            color = Color(0xFFEFF1F0),
                            topLeft = Offset(left, 0f),
                            size = Size(barWidth, height),
                            cornerRadius = CornerRadius(barWidth / 2, barWidth / 2)
                        )

                        // Active filled bar
                        if (barHeight > 0f) {
                            drawRoundRect(
                                color = barColor,
                                topLeft = Offset(left, top),
                                size = Size(barWidth, barHeight),
                                cornerRadius = CornerRadius(barWidth / 2, barWidth / 2)
                            )
                        }
                    }
                }

                // X-axis Day labels
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    data.forEach { stat ->
                        Text(
                            text = stat.dayLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF707978),
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Values readout row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                data.forEach { stat ->
                    val v = valueExtractor(stat)
                    val formatted = if (v >= 1000) "${(v / 1000).toInt()}k" else if (v % 1f == 0f) "${v.toInt()}" else "%.1f".format(v)
                    Text(
                        text = formatted,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF002020),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
fun SimpleLineChart(
    title: String,
    subtitle: String,
    data: List<DailyStat>,
    valueExtractor: (DailyStat) -> Float?,
    unit: String,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE0E3E1)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF002020)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF3F4948)
            )

            Spacer(modifier = Modifier.height(18.dp))

            val values = data.map { valueExtractor(it) }
            val validValues = values.filterNotNull()
            val minVal = (validValues.minOrNull() ?: 50f) - 2f
            val maxVal = (validValues.maxOrNull() ?: 80f) + 2f
            val range = (maxVal - minVal).coerceAtLeast(1f)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(135.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height - 22.dp.toPx()
                    val count = data.size.coerceAtLeast(1)
                    val spacing = width / count

                    // Grid line
                    drawLine(
                        color = Color(0xFFEFF1F0),
                        start = Offset(0f, height),
                        end = Offset(width, height),
                        strokeWidth = 1.dp.toPx()
                    )

                    val path = Path()
                    var hasStarted = false
                    val points = mutableListOf<Offset>()

                    data.forEachIndexed { index, stat ->
                        val v = valueExtractor(stat)
                        if (v != null) {
                            val x = index * spacing + spacing / 2
                            val y = height - ((v - minVal) / range * height).coerceIn(0f, height)
                            val pt = Offset(x, y)
                            points.add(pt)
                            if (!hasStarted) {
                                path.moveTo(x, y)
                                hasStarted = true
                            } else {
                                path.lineTo(x, y)
                            }
                        }
                    }

                    if (hasStarted) {
                        drawPath(
                            path = path,
                            color = lineColor,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    points.forEach { pt ->
                        drawCircle(
                            color = Color.White,
                            radius = 5.dp.toPx(),
                            center = pt
                        )
                        drawCircle(
                            color = lineColor,
                            radius = 3.5.dp.toPx(),
                            center = pt
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    data.forEach { stat ->
                        Text(
                            text = stat.dayLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF707978),
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Values
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                data.forEach { stat ->
                    val v = valueExtractor(stat)
                    val formatted = if (v != null) "%.1f".format(v) else "-"
                    Text(
                        text = formatted,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF002020),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}
