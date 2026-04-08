package com.ashish.myexpensetracker.ui.components.graphs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

data class ExpensePoint(val label: String, val amount: Float)

enum class ChartPeriod(val label: String) {
    WEEK("Week"),
    MONTH("Month")
}

private val weeklyData = listOf(
    ExpensePoint("Mon", 120f),
    ExpensePoint("Tue", 340f),
    ExpensePoint("Wed", 210f),
    ExpensePoint("Thu", 480f),
    ExpensePoint("Fri", 390f),
    ExpensePoint("Sat", 640f),
    ExpensePoint("Sun", 200f)
)

private val monthlyData = listOf(
    ExpensePoint("Jan", 980f),
    ExpensePoint("Feb", 640f),
    ExpensePoint("Mar", 1100f),
    ExpensePoint("Apr", 880f),
    ExpensePoint("May", 350f),
    ExpensePoint("Jun", 720f),
    ExpensePoint("Jul", 540f),
    ExpensePoint("Aug", 900f),
    ExpensePoint("Sep", 660f),
    ExpensePoint("Oct", 1200f),
    ExpensePoint("Nov", 430f),
    ExpensePoint("Dec", 780f)
)

@Composable
fun ExpenseLineChart(
    weeklyExpenses: List<ExpensePoint> = weeklyData,
    monthlyExpenses: List<ExpensePoint> = monthlyData,
    currencySymbol: String = "Rs",
    modifier: Modifier = Modifier
) {
    var selectedPeriod by remember { mutableStateOf(ChartPeriod.WEEK) }
    var selectedPointIndex by remember { mutableIntStateOf(-1) }

    val drawProgress = remember { Animatable(0f) }
    val data = if (selectedPeriod == ChartPeriod.WEEK) weeklyExpenses else monthlyExpenses
    var zoom by remember { mutableFloatStateOf(1f) }

    val colorScheme = MaterialTheme.colorScheme
    val cardBackground = colorScheme.surfaceVariant.copy(alpha = 0.45f)
    val lineStart = if (colorScheme.primary.red > 0.5f) colorScheme.primary else Color(0xFF00BFA5)
    val lineEnd = if (colorScheme.tertiary.red > 0.5f) colorScheme.tertiary else Color(0xFF64FFDA)
    val fillBottom = Color.Transparent
    val accentColor = colorScheme.primary
    val gridColor = colorScheme.outline.copy(alpha = 0.34f)
    val labelColor = colorScheme.onSurfaceVariant
    val titleColor = colorScheme.onSurface

    val minPointSlotWidth: Dp = 40.dp
    val leftAxisPadding: Dp = 34.dp
    val density = LocalDensity.current
    val chartWidth = with(density) {
        (data.size * minPointSlotWidth.toPx() * zoom + leftAxisPadding.toPx()).toDp()
    }

    LaunchedEffect(selectedPeriod) {
        selectedPointIndex = -1
        drawProgress.snapTo(0f)
        drawProgress.animateTo(
            1f,
            animationSpec = tween(durationMillis = 900, easing = EaseInOutCubic)
        )
    }

    val totalExpense = data.sumOf { it.amount.toDouble() }.toFloat()
    val maxVal = (data.maxOfOrNull { it.amount } ?: 1f) * 1.15f
    val selectedPoint = data.getOrNull(selectedPointIndex)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(cardBackground)
            .padding(20.dp)
    ) {
        ChartHeader(
            period = selectedPeriod,
            totalExpense = totalExpense,
            selectedPoint = selectedPoint,
            currencySymbol = currencySymbol,
            titleColor = titleColor,
            subtitleColor = labelColor,
            accentColor = accentColor,
            onPeriodChange = { selectedPeriod = it }
        )

        Spacer(Modifier.height(20.dp))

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
            Column {
                Canvas(
                    modifier = Modifier
                        .width(chartWidth)
                        .height(200.dp)
                        .pointerInput(data, selectedPeriod) {
                            detectTapGestures { tapOffset ->
                                if (data.isEmpty()) return@detectTapGestures
                                val idx = ((tapOffset.x / size.width) * (data.size - 1))
                                    .roundToInt()
                                    .coerceIn(0, data.lastIndex)
                                selectedPointIndex = if (selectedPointIndex == idx) -1 else idx
                            }
                        }
                ) {
                    drawLineChart(
                        data = data,
                        maxVal = maxVal,
                        drawProgress = drawProgress.value,
                        selectedIndex = selectedPointIndex,
                        currencySymbol = currencySymbol,
                        gridColor = gridColor,
                        lineStart = lineStart,
                        lineEnd = lineEnd,
                        fillBottom = fillBottom,
                        axisTextColor = labelColor,
                        accentColor = accentColor
                    )
                }

                Spacer(Modifier.height(12.dp))

                XAxisLabels(
                    modifier = Modifier.width(chartWidth),
                    data = data,
                    selectedIndex = selectedPointIndex,
                    selectedColor = lineEnd,
                    defaultColor = labelColor,
                    onLabelClick = { i ->
                        selectedPointIndex = if (i == selectedPointIndex) -1 else i
                    }
                )
            }
        }

        Text(
            text = "Pinch to zoom, swipe to scroll",
            fontSize = 10.sp,
            color = labelColor,
            modifier = Modifier.padding(top = 6.dp)
        )

        selectedPoint?.let {
            Text(
                text = "${it.label}: $currencySymbol${"%,.0f".format(it.amount)}",
                fontSize = 12.sp,
                color = titleColor,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

@Composable
private fun ChartHeader(
    period: ChartPeriod,
    totalExpense: Float,
    selectedPoint: ExpensePoint?,
    currencySymbol: String,
    titleColor: Color,
    subtitleColor: Color,
    accentColor: Color,
    onPeriodChange: (ChartPeriod) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column {
            Text(
                text = if (selectedPoint != null) "${selectedPoint.label} Spending" else "${period.label}ly Spending",
                fontSize = 12.sp,
                color = subtitleColor
            )
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = currencySymbol,
                    fontSize = 14.sp,
                    color = accentColor
                )
                Spacer(Modifier.width(2.dp))
                Text(
                    text = if (selectedPoint != null) {
                        "%,.0f".format(selectedPoint.amount)
                    } else {
                        "%,.0f".format(totalExpense)
                    },
                    fontSize = 26.sp,
                    color = titleColor
                )
            }
        }

        PeriodToggle(
            selected = period,
            onSelect = onPeriodChange,
            activeColor = accentColor,
            inactiveColor = subtitleColor,
            backgroundColor = MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
private fun PeriodToggle(
    selected: ChartPeriod,
    onSelect: (ChartPeriod) -> Unit,
    activeColor: Color,
    inactiveColor: Color,
    backgroundColor: Color
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(backgroundColor)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        ChartPeriod.entries.forEach { period ->
            val isSelected = period == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (isSelected) activeColor else Color.Transparent)
                    .clickable { onSelect(period) }
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = period.label,
                    fontSize = 12.sp,
                    color = if (isSelected) Color.White else inactiveColor
                )
            }
        }
    }
}

@Composable
private fun XAxisLabels(
    modifier: Modifier = Modifier,
    data: List<ExpensePoint>,
    selectedIndex: Int,
    selectedColor: Color,
    defaultColor: Color,
    onLabelClick: (Int) -> Unit
) {
    val step = if (data.size > 7) 2 else 1
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        data.forEachIndexed { i, point ->
            val show = i % step == 0
            val isSelected = i == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onLabelClick(i) },
                contentAlignment = Alignment.Center
            ) {
                if (show) {
                    Text(
                        text = point.label,
                        fontSize = 10.sp,
                        color = if (isSelected) selectedColor else defaultColor
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawLineChart(
    data: List<ExpensePoint>,
    maxVal: Float,
    drawProgress: Float,
    selectedIndex: Int,
    currencySymbol: String,
    gridColor: Color,
    lineStart: Color,
    lineEnd: Color,
    fillBottom: Color,
    axisTextColor: Color,
    accentColor: Color
) {
    if (data.size < 2) return

    val w = size.width
    val h = size.height
    val paddingTop = 16f
    val paddingBottom = 8f
    val chartH = h - paddingTop - paddingBottom
    val stepX = w / (data.size - 1).toFloat()

    fun xAt(i: Int) = i * stepX
    fun yAt(v: Float) = paddingTop + chartH * (1f - v / maxVal)

    val points = data.mapIndexed { i, p -> Offset(xAt(i), yAt(p.amount)) }

    val visibleCount = (points.size * drawProgress).coerceIn(1f, points.size.toFloat())
    val fullSegments = visibleCount.toInt().coerceAtMost(points.size - 1)
    val partial = visibleCount - fullSegments.toFloat()

    val gridCount = 4
    repeat(gridCount + 1) { i ->
        val y = paddingTop + chartH * i / gridCount.toFloat()
        drawLine(
            color = gridColor,
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = 1f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
        )
    }

    val paint = android.graphics.Paint().apply {
        color = android.graphics.Color.argb(
            180,
            (axisTextColor.red * 255).toInt(),
            (axisTextColor.green * 255).toInt(),
            (axisTextColor.blue * 255).toInt()
        )
        textSize = 28f
        textAlign = android.graphics.Paint.Align.LEFT
        isAntiAlias = true
    }
    drawContext.canvas.nativeCanvas.apply {
        repeat(gridCount + 1) { i ->
            val value = maxVal * (1f - i.toFloat() / gridCount)
            val y = paddingTop + chartH * i / gridCount.toFloat()
            drawText("$currencySymbol${"%,.0f".format(value)}", 8f, y - 6f, paint)
        }
    }

    val fillPath = Path().apply {
        moveTo(points[0].x, h)
        lineTo(points[0].x, points[0].y)
        for (i in 0 until fullSegments) {
            val p0 = points[i]
            val p1 = if (i + 1 < points.size) points[i + 1] else break
            val cx = (p0.x + p1.x) / 2f
            cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
        }
        if (fullSegments < points.size - 1 && partial > 0f) {
            val p0 = points[fullSegments]
            val p1 = points[fullSegments + 1]
            val tx = p0.x + (p1.x - p0.x) * partial
            val ty = p0.y + (p1.y - p0.y) * partial
            lineTo(tx, ty)
        }
        lineTo(
            x = if (fullSegments < points.size - 1) {
                points[fullSegments].x + (points[fullSegments + 1].x - points[fullSegments].x) * partial
            } else {
                points[fullSegments].x
            },
            y = h
        )
        close()
    }

    drawPath(
        path = fillPath,
        brush = Brush.verticalGradient(
            colors = listOf(lineEnd.copy(alpha = 0.45f), fillBottom),
            startY = paddingTop,
            endY = h
        )
    )

    val linePath = Path().apply {
        moveTo(points[0].x, points[0].y)
        for (i in 0 until fullSegments) {
            val p0 = points[i]
            val p1 = points[i + 1]
            val cx = (p0.x + p1.x) / 2f
            cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
        }
        if (fullSegments < points.size - 1 && partial > 0f) {
            val p0 = points[fullSegments]
            val p1 = points[fullSegments + 1]
            lineTo(p0.x + (p1.x - p0.x) * partial, p0.y + (p1.y - p0.y) * partial)
        }
    }

    drawPath(
        path = linePath,
        brush = Brush.linearGradient(
            colors = listOf(lineStart, lineEnd),
            start = Offset(0f, h),
            end = Offset(w, 0f)
        ),
        style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    if (selectedIndex in data.indices) {
        val pt = points[selectedIndex]

        drawLine(
            color = accentColor.copy(alpha = 0.4f),
            start = Offset(pt.x, paddingTop),
            end = Offset(pt.x, h),
            strokeWidth = 1.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
        )

        drawCircle(color = accentColor.copy(alpha = 0.18f), radius = 16f, center = pt)
        drawCircle(color = accentColor.copy(alpha = 0.4f), radius = 8f, center = pt)
        drawCircle(color = accentColor, radius = 4.5f, center = pt)
        drawCircle(color = Color.White, radius = 2.5f, center = pt)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF111318)
@Composable
private fun ExpenseLineChartPreview() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF111318))
            .padding(16.dp)
    ) {
        ExpenseLineChart()
    }
}
