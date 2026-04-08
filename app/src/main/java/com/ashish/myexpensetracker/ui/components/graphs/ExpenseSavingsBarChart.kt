package com.ashish.myexpensetracker.ui.components.graphs

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalDensity
import kotlin.math.roundToInt

data class ExpenseSavingsBarPoint(
    val label: String,
    val expense: Float,
    val savings: Float
)

@Composable
fun ExpenseSavingsBarChart(
    points: List<ExpenseSavingsBarPoint>,
    currencySymbol: String,
    year: Int,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) return

    val peakTotal = points.maxOfOrNull { (it.expense + it.savings) }?.coerceAtLeast(1f) ?: 1f
    val yMax = ((peakTotal * 1.2f) / 100f).roundToInt().coerceAtLeast(1) * 100f
    var zoom by remember { mutableFloatStateOf(1f) }
    var selectedIndex by remember { mutableIntStateOf(-1) }

    val colorScheme = MaterialTheme.colorScheme
    val chartCardBackground = colorScheme.surfaceVariant.copy(alpha = 0.45f)
    val chartGridColor = colorScheme.outline.copy(alpha = 0.34f)
    val expenseBarColor = colorScheme.onSurface.copy(alpha = 0.28f)
    val selectedExpenseBarColor = colorScheme.onSurface.copy(alpha = 0.42f)
    val labelMuted = colorScheme.onSurfaceVariant
    val yAxisMuted = colorScheme.onSurfaceVariant
    val savingsGradientTop = colorScheme.primary.copy(alpha = 0.45f)
    val savingsGradientBottom = colorScheme.tertiary

    val minBarSlotWidth: Dp = 36.dp
    val horizontalPadding: Dp = 14.dp
    val leftAxisPadding: Dp = 34.dp
    val density = LocalDensity.current
    val chartWidth = with(density) {
        (points.size * minBarSlotWidth.toPx() * zoom + leftAxisPadding.toPx() + horizontalPadding.toPx()).toDp()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(chartCardBackground)
            .padding(14.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(Unit) {
                    detectTransformGestures { _, _, gestureZoom, _ ->
                        zoom = (zoom * gestureZoom).coerceIn(0.7f, 2.8f)
                    }
                }
                .horizontalScroll(rememberScrollState())
        ) {
            Canvas(
                modifier = Modifier
                    .width(chartWidth)
                    .height(210.dp)
                    .pointerInput(points, zoom) {
                        detectTapGestures { tapOffset ->
                            if (points.isEmpty()) return@detectTapGestures
                            val leftAxisPaddingPx = leftAxisPadding.toPx()
                            val plotWidth = size.width - leftAxisPaddingPx
                            if (tapOffset.x < leftAxisPaddingPx || plotWidth <= 0f) {
                                selectedIndex = -1
                                return@detectTapGestures
                            }
                            val slotWidth = plotWidth / points.size
                            val rawIndex = ((tapOffset.x - leftAxisPaddingPx) / slotWidth).toInt()
                            val idx = rawIndex.coerceIn(0, points.lastIndex)
                            selectedIndex = if (selectedIndex == idx) -1 else idx
                        }
                    }
            ) {
            val leftAxisPaddingPx = leftAxisPadding.toPx()
            val topPadding = 10f
            val bottomPadding = 26f
            val plotWidth = size.width - leftAxisPaddingPx
            val chartHeight = size.height - topPadding - bottomPadding
            val slotWidth = plotWidth / points.size
            val barWidth = slotWidth * 0.52f
            val corner = CornerRadius(7f, 7f)

            repeat(4) { i ->
                val y = topPadding + chartHeight * (i / 3f)
                drawLine(
                    color = chartGridColor,
                    start = Offset(leftAxisPaddingPx, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 7f))
                )
            }

            val axisTextPaint = android.graphics.Paint().apply {
                color = android.graphics.Color.argb(
                    180,
                    (yAxisMuted.red * 255).toInt(),
                    (yAxisMuted.green * 255).toInt(),
                    (yAxisMuted.blue * 255).toInt()
                )
                textSize = 24f
                textAlign = android.graphics.Paint.Align.LEFT
                isAntiAlias = true
            }
            drawContext.canvas.nativeCanvas.apply {
                repeat(4) { i ->
                    val v = yMax * (1f - i / 3f)
                    val y = topPadding + chartHeight * (i / 3f) + 8f
                    drawText("$currencySymbol${"%.0f".format(v)}", 0f, y, axisTextPaint)
                }
            }

            points.forEachIndexed { index, point ->
                val gx = leftAxisPaddingPx + slotWidth * index
                val barLeft = gx + (slotWidth - barWidth) / 2f

                val total = (point.expense + point.savings).coerceAtLeast(0f)
                val totalHeight = (total / yMax) * chartHeight
                val totalTop = topPadding + chartHeight - totalHeight

                // Base single bar in expense tone.
                drawRoundRect(
                    color = if (index == selectedIndex) {
                        selectedExpenseBarColor
                    } else {
                        expenseBarColor
                    },
                    topLeft = Offset(barLeft, totalTop),
                    size = Size(barWidth, totalHeight),
                    cornerRadius = corner
                )

                // Savings segment stacked at the top of the same bar.
                val savingsHeight = (point.savings.coerceAtLeast(0f) / yMax) * chartHeight
                val savingsTop = totalTop

                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(savingsGradientTop, savingsGradientBottom),
                        startY = savingsTop,
                        endY = savingsTop + savingsHeight
                    ),
                    topLeft = Offset(barLeft, savingsTop),
                    size = Size(barWidth, savingsHeight),
                    cornerRadius = corner
                )

                if (index == selectedIndex) {
                    drawRoundRect(
                        color = colorScheme.primary.copy(alpha = 0.28f),
                        topLeft = Offset(barLeft - 2f, totalTop - 2f),
                        size = Size(barWidth + 4f, totalHeight + 4f),
                        cornerRadius = CornerRadius(9f, 9f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
                    )
                }

                drawContext.canvas.nativeCanvas.apply {
                    val labelPaint = android.graphics.Paint().apply {
                        color = android.graphics.Color.argb(
                            200,
                            (labelMuted.red * 255).toInt(),
                            (labelMuted.green * 255).toInt(),
                            (labelMuted.blue * 255).toInt()
                        )
                        textSize = 22f
                        textAlign = android.graphics.Paint.Align.CENTER
                        isAntiAlias = true
                    }
                    drawText(
                        point.label,
                        barLeft + barWidth / 2f,
                        size.height - 4f,
                        labelPaint
                    )
                }
            }
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Current margin: $year",
                fontSize = 12.sp,
                color = yAxisMuted
            )
            val current = points.last()
            Text(
                text = "$currencySymbol${"%.0f".format(current.savings)}  /  $currencySymbol${"%.0f".format(current.expense)}",
                fontSize = 12.sp,
                color = colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
        }

        Text(
            text = "Pinch to zoom, swipe to scroll",
            fontSize = 10.sp,
            color = labelMuted,
            modifier = Modifier.padding(top = 6.dp)
        )

        points.getOrNull(selectedIndex)?.let { selected ->
            val total = selected.expense + selected.savings
            Text(
                text = "${selected.label}: Savings $currencySymbol${"%.0f".format(selected.savings)} | Expense $currencySymbol${"%.0f".format(selected.expense)} | Total $currencySymbol${"%.0f".format(total)}",
                fontSize = 12.sp,
                color = colorScheme.onSurface,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}
