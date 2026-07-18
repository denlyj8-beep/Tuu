package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.CategorySpending
import com.example.ui.DailySpending
import java.util.Locale

@Composable
fun DonutChart(
    categoryTotals: List<CategorySpending>,
    totalSpent: Double,
    modifier: Modifier = Modifier
) {
    val animationProgress = remember { Animatable(0f) }

    LaunchedEffect(categoryTotals) {
        animationProgress.snapTo(0f)
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800)
        )
    }

    val primaryColor = MaterialTheme.colorScheme.onSurface

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left pane: Donut Canvas
        Box(
            modifier = Modifier
                .size(150.dp)
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 14.dp.toPx()
                val radius = (size.minDimension - strokeWidth) / 2
                val centerOffset = Offset(size.width / 2, size.height / 2)
                val rectSize = Size(radius * 2, radius * 2)
                val topLeft = Offset(centerOffset.x - radius, centerOffset.y - radius)

                if (categoryTotals.isEmpty()) {
                    // Empty state circle
                    drawArc(
                        color = Color.LightGray.copy(alpha = 0.3f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = rectSize,
                        style = Stroke(width = strokeWidth)
                    )
                } else {
                    var startAngle = -90f
                    categoryTotals.forEach { spending ->
                        val sweepAngle = (spending.percentage / 100f) * 360f * animationProgress.value
                        if (sweepAngle > 0f) {
                            drawArc(
                                color = parseHexColor(spending.category.colorHex),
                                startAngle = startAngle,
                                sweepAngle = sweepAngle,
                                useCenter = false,
                                topLeft = topLeft,
                                size = rectSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }
                        startAngle += (spending.percentage / 100f) * 360f
                    }
                }
            }

            // Central Total Indicator
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Total",
                    style = MaterialTheme.typography.labelMedium,
                    color = primaryColor.copy(alpha = 0.6f)
                )
                Text(
                    text = String.format(Locale.US, "₹%.2f", totalSpent),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = primaryColor,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Right pane: Legend
        Column(
            modifier = Modifier.weight(1.2f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (categoryTotals.isEmpty()) {
                Text(
                    text = "No spending registered",
                    style = MaterialTheme.typography.bodyMedium,
                    color = primaryColor.copy(alpha = 0.6f)
                )
            } else {
                categoryTotals.take(4).forEach { spending ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(
                                    color = parseHexColor(spending.category.colorHex),
                                    shape = RoundedCornerShape(3.dp)
                                )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = spending.category.name,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1
                            )
                            Text(
                                text = String.format(Locale.US, "₹%.2f (%.1f%%)", spending.totalAmount, spending.percentage),
                                style = MaterialTheme.typography.labelSmall,
                                color = primaryColor.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
                if (categoryTotals.size > 4) {
                    val othersTotal = categoryTotals.drop(4).sumOf { it.totalAmount }
                    val othersPercent = categoryTotals.drop(4).sumOf { it.percentage.toDouble() }.toFloat()
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(
                                    color = Color.Gray,
                                    shape = RoundedCornerShape(3.dp)
                                )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Others",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1
                            )
                            Text(
                                text = String.format(Locale.US, "₹%.2f (%.1f%%)", othersTotal, othersPercent),
                                style = MaterialTheme.typography.labelSmall,
                                color = primaryColor.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TrendChart(
    dailyTrend: List<DailySpending>,
    modifier: Modifier = Modifier
) {
    val maxSpent = dailyTrend.maxOfOrNull { it.amount } ?: 0.0
    val animationProgress = remember { Animatable(0f) }

    LaunchedEffect(dailyTrend) {
        animationProgress.snapTo(0f)
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1000)
        )
    }

    val labelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
    val barColor = MaterialTheme.colorScheme.primary

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "Daily Trend",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                val paddingLeft = 32.dp.toPx()
                val paddingBottom = 20.dp.toPx()
                
                val chartWidth = width - paddingLeft
                val chartHeight = height - paddingBottom

                // Draw background grid lines (3 levels)
                val gridLines = 3
                for (i in 0..gridLines) {
                    val y = chartHeight * i / gridLines
                    drawLine(
                        color = gridColor,
                        start = Offset(paddingLeft, y),
                        end = Offset(width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                if (maxSpent > 0 && dailyTrend.isNotEmpty()) {
                    val barWidth = (chartWidth / dailyTrend.size) * 0.7f
                    val gapWidth = (chartWidth / dailyTrend.size) * 0.3f

                    dailyTrend.forEachIndexed { index, daily ->
                        val barHeight = (daily.amount / maxSpent).toFloat() * chartHeight * animationProgress.value
                        val x = paddingLeft + (index * (barWidth + gapWidth)) + (gapWidth / 2)
                        val y = chartHeight - barHeight

                        if (barHeight > 0) {
                            drawRoundRect(
                                color = barColor,
                                topLeft = Offset(x, y),
                                size = Size(barWidth, barHeight),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx())
                            )
                        }
                    }
                }
            }

            // Simple Axis values overlay
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(32.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = String.format(Locale.US, "₹%.0f", maxSpent),
                    fontSize = 9.sp,
                    color = labelColor
                )
                Text(
                    text = String.format(Locale.US, "₹%.0f", maxSpent / 2),
                    fontSize = 9.sp,
                    color = labelColor
                )
                Text(
                    text = "₹0",
                    fontSize = 9.sp,
                    color = labelColor
                )
            }
        }

        // Draw horizontal label milestones (e.g. Day 1, Day 10, Day 20, Day 30)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 32.dp, top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Day 1", fontSize = 10.sp, color = labelColor)
            if (dailyTrend.size >= 15) {
                Text(text = "Day 15", fontSize = 10.sp, color = labelColor)
            }
            if (dailyTrend.isNotEmpty()) {
                Text(text = "Day ${dailyTrend.size}", fontSize = 10.sp, color = labelColor)
            }
        }
    }
}
