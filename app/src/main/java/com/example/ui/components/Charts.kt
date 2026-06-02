package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

data class ChartSegment(
    val label: String,
    val amount: Double,
    val color: Color
)

@Composable
fun DonutProgressChart(
    segments: List<ChartSegment>,
    modifier: Modifier = Modifier
) {
    val total = segments.sumOf { it.amount }
    
    // Draw the segments
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidthPx = 8.dp.toPx()
            
            // Draw background track
            drawCircle(
                color = Color(0xFF161616),
                radius = (size.minDimension - strokeWidthPx) / 2,
                style = Stroke(width = strokeWidthPx)
            )

            if (total > 0f) {
                var currentAngle = -90f
                segments.forEach { segment ->
                    val sweepAngle = ((segment.amount / total) * 360f).toFloat()
                    
                    drawArc(
                        color = segment.color,
                        startAngle = currentAngle,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round),
                        size = androidx.compose.ui.geometry.Size(
                            width = size.width - strokeWidthPx,
                            height = size.height - strokeWidthPx
                        ),
                        topLeft = androidx.compose.ui.geometry.Offset(
                            x = strokeWidthPx / 2,
                            y = strokeWidthPx / 2
                        )
                    )
                    currentAngle += sweepAngle
                }
            } else {
                // If no entries, draw a default placeholder track
                drawArc(
                    color = Color.DarkGray,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidthPx),
                    size = androidx.compose.ui.geometry.Size(
                        width = size.width - strokeWidthPx,
                        height = size.height - strokeWidthPx
                    ),
                    topLeft = androidx.compose.ui.geometry.Offset(
                        x = strokeWidthPx / 2,
                        y = strokeWidthPx / 2
                    )
                )
            }
        }

        // Center content showing total
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            val maxPct = if (total > 0f) {
                val maxSeg = segments.maxByOrNull { it.amount }
                if (maxSeg != null) "${((maxSeg.amount / total) * 100).toInt()}%" else "0%"
            } else "0%"

            Text(
                text = maxPct,
                color = PremiumText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Max",
                color = Slate400,
                fontSize = 10.sp
            )
        }
    }
}
