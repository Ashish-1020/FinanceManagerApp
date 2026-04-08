package com.ashish.myexpensetracker.ui.components.graphs


import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.*

// ─── Data model ───────────────────────────────────────────────────────────────

data class ExpenseCategory(
    val name: String,
    val amount: Float,
    val color: Color
)

@Composable
fun ExpensePieChart(
    categories: List<ExpenseCategory> ,
    currencySymbol: String = "₹",
    modifier: Modifier = Modifier
) {
        val colorScheme = MaterialTheme.colorScheme

    val total = categories.sumOf { it.amount.toDouble() }.toFloat()
    if (total == 0f || categories.isEmpty()) return

    // Pre-compute sweep angles once
    val sweepAngles = remember(categories) {
        categories.map { it.amount / total * 360f }
    }

    // ── Rotation state ────────────────────────────────────────────────────────
    // chartRotation: the actual rotation angle applied to the canvas.
    // We animate it so it can coast after a fling gesture.
    val chartRotation = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()

    // ── Explode / selection state ─────────────────────────────────────────────
    var selectedIndex by remember { mutableIntStateOf(-1) }

    // One Animatable per slice for the explode offset
    val explodeOffsets = remember(categories.size) {
        List(categories.size) { Animatable(0f) }
    }

    // Animate explode when selection changes
    LaunchedEffect(selectedIndex) {
        explodeOffsets.forEachIndexed { i, anim ->
            launch {
                anim.animateTo(
                    targetValue = if (i == selectedIndex) 24f else 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
        }
    }

    // ── Gesture tracking ──────────────────────────────────────────────────────
    val velocityTracker = remember { VelocityTracker() }
    var lastAngle by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var pointerDownPos by remember { mutableStateOf(Offset.Zero) }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ── Canvas ────────────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .size(300.dp)
                // Drag → rotate
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            isDragging = true
                            coroutineScope.launch { chartRotation.stop() }
                            val center = Offset(size.width / 2f, size.height / 2f)
                            lastAngle = atan2(
                                (offset.y - center.y).toDouble(),
                                (offset.x - center.x).toDouble()
                            ).toFloat()
                            velocityTracker.resetTracking()
                            velocityTracker.addPosition(
                                System.nanoTime() / 1_000_000L,
                                offset
                            )
                        },
                        onDrag = { change, _ ->
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val currentAngle = atan2(
                                (change.position.y - center.y).toDouble(),
                                (change.position.x - center.x).toDouble()
                            ).toFloat()
                            val delta = Math.toDegrees(
                                (currentAngle - lastAngle).toDouble()
                            ).toFloat()
                            lastAngle = currentAngle
                            coroutineScope.launch {
                                chartRotation.snapTo(chartRotation.value + delta)
                            }
                            velocityTracker.addPosition(
                                System.nanoTime() / 1_000_000L,
                                change.position
                            )
                            change.consume()
                        },
                        onDragEnd = {
                            isDragging = false
                            val velocity = velocityTracker.calculateVelocity()
                            val speed = sqrt(
                                velocity.x.pow(2) + velocity.y.pow(2)
                            ) / (size.width / 2f)
                            val angularVelocityDeg = Math.toDegrees(speed.toDouble()).toFloat()
                            val sign = if (velocity.x > 0) 1f else -1f
                            coroutineScope.launch {
                                chartRotation.animateTo(
                                    targetValue = chartRotation.value + sign * angularVelocityDeg * 0.25f,
                                    animationSpec = tween(
                                        durationMillis = 900,
                                        easing = FastOutSlowInEasing
                                    )
                                )
                            }
                        }
                    )
                }
                .pointerInput(sweepAngles, chartRotation.value) {
                    detectTapGestures { offset ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val dx = offset.x - center.x
                        val dy = offset.y - center.y
                        val radius = sqrt(dx * dx + dy * dy)
                        val maxRadius = size.width / 2f
                        if (radius > maxRadius) return@detectTapGestures


                        var tapAngle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                        tapAngle = ((tapAngle - chartRotation.value) % 360f + 360f) % 360f


                        var adjusted = (tapAngle + 90f) % 360f

                        var cumulative = 0f
                        var hit = -1
                        for (i in sweepAngles.indices) {
                            cumulative += sweepAngles[i]
                            if (adjusted < cumulative) {
                                hit = i
                                break
                            }
                        }
                        selectedIndex = if (hit == selectedIndex) -1 else hit
                    }
                }
        ) {
            val explodeValues = explodeOffsets.map { it.value }

            Canvas(modifier = Modifier.fillMaxSize()) {
                drawPieChart(
                    categories = categories,
                    sweepAngles = sweepAngles,
                    explodeOffsets = explodeValues,
                    selectedIndex = selectedIndex,
                    rotation = chartRotation.value,
                    currencySymbol = currencySymbol,
                    strokeColor = colorScheme.surface,
                    centerColor = colorScheme.surface,
                    centerTitleColor = colorScheme.onSurfaceVariant,
                    centerAmountColor = colorScheme.onSurface,
                    sliceLabelColor = colorScheme.onSurface
                )
            }
        }

        Spacer(Modifier.height(20.dp))

         Legend(
            categories = categories,
            total = total,
            selectedIndex = selectedIndex,
            onItemClick = { i -> selectedIndex = if (i == selectedIndex) -1 else i }
        )

     if (selectedIndex >= 0) {
            Spacer(Modifier.height(12.dp))
            DetailCard(
                category = categories[selectedIndex],
                total = total,
                percentage = sweepAngles[selectedIndex] / 360f * 100f,
                currencySymbol = currencySymbol
            )
        }
    }
}


private fun DrawScope.drawPieChart(
    categories: List<ExpenseCategory>,
    sweepAngles: List<Float>,
    explodeOffsets: List<Float>,
    selectedIndex: Int,
    rotation: Float,
    currencySymbol: String,
    strokeColor: Color,
    centerColor: Color,
    centerTitleColor: Color,
    centerAmountColor: Color,
    sliceLabelColor: Color
) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val radius = minOf(cx, cy) - 28f
    val arcSize = Size(radius * 2f, radius * 2f)

    rotate(degrees = rotation, pivot = Offset(cx, cy)) {
        var startAngle = -90f

        categories.forEachIndexed { i, category ->
            val sweep = sweepAngles[i]
            val midAngle = Math.toRadians((startAngle + sweep / 2f).toDouble())

            val explode = explodeOffsets[i]
            val ox = (cos(midAngle) * explode).toFloat()
            val oy = (sin(midAngle) * explode).toFloat()

            val topLeft = Offset(cx - radius + ox, cy - radius + oy)

            drawArc(
                color = category.color,
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = true,
                topLeft = topLeft,
                size = arcSize
            )
            drawArc(
                color = strokeColor,
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = true,
                topLeft = topLeft,
                size = arcSize,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
            )
            if (sweep >= 15f) {
                val labelRadius = radius * 0.68f
                val lx = cx + cos(midAngle).toFloat() * labelRadius + ox
                val ly = cy + sin(midAngle).toFloat() * labelRadius + oy
                val pct = "%.1f%%".format(sweep / 360f * 100f)

                drawContext.canvas.nativeCanvas.apply {
                    val paint = android.graphics.Paint().apply {
                        color = sliceLabelColor.toArgb()
                        textSize = if (selectedIndex == i) 36f else 30f
                        textAlign = android.graphics.Paint.Align.CENTER
                        isFakeBoldText = true
                        isAntiAlias = true
                        setShadowLayer(4f, 0f, 1f, android.graphics.Color.argb(120, 0, 0, 0))
                    }
                    drawText(pct, lx, ly + paint.textSize / 3f, paint)
                }
            }

            startAngle += sweep
        }
    }

    drawCircle(
        color = centerColor,
        radius = radius * 0.35f,
        center = Offset(cx, cy)
    )

    drawContext.canvas.nativeCanvas.apply {
        val paint = android.graphics.Paint().apply {
            color = centerTitleColor.toArgb()
            textSize = 28f
            textAlign = android.graphics.Paint.Align.CENTER
            isFakeBoldText = true
            isAntiAlias = true
        }
        drawText("Total", cx, cy - 10f, paint)
        paint.textSize = 24f
        paint.isFakeBoldText = false
        paint.color = centerAmountColor.toArgb()
        drawText("$currencySymbol${"%,.0f".format(categories.sumOf { it.amount.toDouble() })}", cx, cy + 22f, paint)
    }
}


@Composable
private fun Legend(
    categories: List<ExpenseCategory>,
    total: Float,
    selectedIndex: Int,
    onItemClick: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Two-column grid
        val rows = (categories.size + 1) / 2
        repeat(rows) { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (col in 0..1) {
                    val idx = row * 2 + col
                    if (idx < categories.size) {
                        LegendItem(
                            category = categories[idx],
                            total = total,
                            isSelected = idx == selectedIndex,
                            modifier = Modifier.weight(1f),
                            onClick = { onItemClick(idx) }
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendItem(
    category: ExpenseCategory,
    total: Float,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = if (isSelected)
            category.color.copy(alpha = 0.15f)
        else
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        tonalElevation = if (isSelected) 4.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .let {
                        it.then(
                            Modifier.wrapContentSize(Alignment.Center)
                        )
                    }
            ) {
                Canvas(modifier = Modifier.size(12.dp)) {
                    drawCircle(color = category.color)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1
                )
                Text(
                    text = "%.1f%%".format(category.amount / total * 100f),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}


@Composable
private fun DetailCard(
    category: ExpenseCategory,
    total: Float,
    percentage: Float,
    currencySymbol: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = category.color.copy(alpha = 0.12f)
        ),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = category.color
                )
                Text(
                    text = "$currencySymbol${"%.2f".format(category.amount)}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "%.1f%%".format(percentage),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = category.color
                )
                Text(
                    text = "of total",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        }

        LinearProgressIndicator(
            progress = { category.amount / total },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp),
            color = category.color,
            trackColor = category.color.copy(alpha = 0.2f)
        )
    }
}


