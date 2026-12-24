package com.finpulse.feature.analytics

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.finpulse.core.model.MonthlyPoint
import com.finpulse.core.ui.theme.ExpenseRed
import com.finpulse.core.ui.theme.IncomeGreen

data class PieSlice(
    val value: Long,
    val color: Color,
    val label: String,
)

@Composable
fun PieChartCanvas(
    slices: List<PieSlice>,
    modifier: Modifier = Modifier,
    size: Dp = 220.dp,
    strokeWidth: Dp = 30.dp,
    centerContent: @Composable () -> Unit = {},
) {
    val total = slices.sumOf { it.value }.coerceAtLeast(1L)
    val progress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 700),
        label = "pieProgress",
    )

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2f
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            val topLeft = Offset(inset, inset)
            var startAngle = -90f

            slices.forEach { slice ->
                val sweep = (slice.value.toFloat() / total.toFloat()) * 360f * progress
                if (sweep > 0f) {
                    val gap = if (slices.size > 1) 1.5f else 0f
                    drawArc(
                        color = slice.color,
                        startAngle = startAngle,
                        sweepAngle = (sweep - gap).coerceAtLeast(0f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke),
                    )
                }
                startAngle += sweep
            }
        }
        centerContent()
    }
}

@Composable
fun BarChartCanvas(
    points: List<MonthlyPoint>,
    modifier: Modifier = Modifier,
    height: Dp = 180.dp,
) {
    val maxValue = points.maxOfOrNull { maxOf(it.income, it.expense) }?.coerceAtLeast(1L) ?: 1L
    val progress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 600),
        label = "barsProgress",
    )

    Canvas(modifier = modifier.fillMaxWidth().height(height)) {
        if (points.isEmpty()) return@Canvas
        val groupWidth = size.width / points.size
        val barWidth = (groupWidth * 0.22f).coerceAtMost(26.dp.toPx())
        val gap = 4.dp.toPx()
        val maxBarHeight = size.height * 0.95f
        val radius = CornerRadius(barWidth / 2f, barWidth / 2f)

        points.forEachIndexed { index, point ->
            val centerX = groupWidth * index + groupWidth / 2f
            val incomeHeight = (point.income.toFloat() / maxValue.toFloat()) * maxBarHeight * progress
            val expenseHeight = (point.expense.toFloat() / maxValue.toFloat()) * maxBarHeight * progress

            if (incomeHeight > 0f) {
                drawRoundRect(
                    color = IncomeGreen,
                    topLeft = Offset(centerX - barWidth - gap / 2f, size.height - incomeHeight),
                    size = Size(barWidth, incomeHeight),
                    cornerRadius = radius,
                )
            }
            if (expenseHeight > 0f) {
                drawRoundRect(
                    color = ExpenseRed,
                    topLeft = Offset(centerX + gap / 2f, size.height - expenseHeight),
                    size = Size(barWidth, expenseHeight),
                    cornerRadius = radius,
                )
            }
        }
    }
}
