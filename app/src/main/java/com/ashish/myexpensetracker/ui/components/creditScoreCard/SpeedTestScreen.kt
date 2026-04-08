package com.ashish.myexpensetracker.ui.components.creditScoreCard

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
@Composable
fun CreditScorePremiumUI(modifier: Modifier = Modifier) {

    var targetScore by remember { mutableStateOf(300) }
    var animatedScore by remember { mutableStateOf(300) }

    val animatedProgress = remember { Animatable(0f) }

    // Animate when score changes
    LaunchedEffect(targetScore) {

        val targetProgress = (targetScore - 300) / 600f

        // Animate pointer
        animatedProgress.animateTo(
            targetProgress,
            animationSpec = tween(1500, easing = EaseOutCubic)
        )
    }

    // Animate number change (counting effect)
    LaunchedEffect(targetScore) {
        val start = animatedScore
        val end = targetScore

        val steps = 30
        val stepDelay = 20L

        for (i in 1..steps) {
            animatedScore = start + ((end - start) * i / steps)
            delay(stepDelay)
        }
        animatedScore = end
    }

    val colorScheme = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(colorScheme.surface),
        contentAlignment = Alignment.Center
    ) {

        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            Text(
                "Your Balances",
                color = colorScheme.onSurface,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                "Manage your multi-currency accounts",
                color = colorScheme.onSurfaceVariant,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(16.dp))

            Box(contentAlignment = Alignment.Center) {

                Canvas(modifier = Modifier.size(260.dp)) {
                    drawSegmentedArc()   // main arc
                    drawDots(colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                    drawPointerProgress(animatedProgress.value)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {

                    Text(
                        text = animatedScore.toString(),
                        fontSize = 42.sp,
                        color = colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = getScoreLabel(animatedScore),
                        color = colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )

                    Text(
                        text = "Last Check just now",
                        color = colorScheme.onSurfaceVariant,
                        fontSize = 10.sp
                    )
                }
            }

           // Spacer(Modifier.height(16.dp))

            // 🔥 BUTTON
            Button(
                onClick = {
                    targetScore = (300..900).random()
                }
            ) {
                Text("Check Credit Score")
            }
        }
    }
}


fun DrawScope.drawSegmentedArc() {

    val stroke = 32f
    val startAngle = 180f
    val gap = 6f

    val radiusPadding = 20f

    val arcSize = Size(
        size.width - radiusPadding,
        size.height - radiusPadding
    )

    val topLeft = Offset(
        radiusPadding / 2,
        radiusPadding / 2
    )

    val segments = listOf(
        Pair(Color(0xFF4DB6AC), 70f),
        Pair(Color(0xFFD16BA5), 40f),
        Pair(Color(0xFF6FA8DC), 30f),
        Pair(Color(0xFFF4D06F), 40f)
    )

    var currentStart = startAngle

    segments.forEach { (color, sweep) ->

        drawArc(
            color = color,
            startAngle = currentStart + gap / 2,
            sweepAngle = sweep - gap,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )

        currentStart += sweep
    }
}




fun DrawScope.drawDots(dotColor: Color) {

    val center = Offset(size.width / 2, size.height / 2)

    val radius = size.minDimension / 2 - 50f
    val totalDots = 40

    val startAngle = 180f
    val sweep = 180f

    for (i in 0..totalDots) {

        val angle = Math.toRadians(
            (startAngle + (sweep / totalDots) * i).toDouble()
        )

        val x = center.x + radius * cos(angle).toFloat()
        val y = center.y + radius * sin(angle).toFloat()

        drawCircle(
            color = dotColor,
            radius = 3f,
            center = Offset(x, y)
        )
    }
}

fun DrawScope.drawPointerProgress(progress: Float) {

    val stroke = 64f

    val angle = 180f + (180f * progress)

    val radius = size.minDimension / 2 - stroke /6

    val center = Offset(size.width / 2, size.height / 2)

    val rad = Math.toRadians(angle.toDouble())

    val x = center.x + radius * cos(rad).toFloat()
    val y = center.y + radius * sin(rad).toFloat()

    val pointerColor = getPointerColor(angle)


    drawCircle(
        color = pointerColor.copy(alpha = 0.08f),
        radius = 60f,
        center = Offset(x, y)
    )

    drawCircle(
        color = pointerColor.copy(alpha = 0.18f),
        radius = 42f,
        center = Offset(x, y)
    )


    drawCircle(
        color = pointerColor.copy(alpha = 0.35f),
        radius = 32f,
        center = Offset(x, y)
    )



    drawCircle(
        color = Color.White,
        radius = 12f,
        center = Offset(x, y)
    )
}
fun getScoreLabel(score: Int): String {
    return when (score) {
        in 300..550 -> "Your Credit Score is Poor"
        in 551..700 -> "Your Credit Score is Average"
        in 701..800 -> "Your Credit Score is Good"
        else -> "Your Credit Score is Excellent"
    }
}

fun getPointerColor(angle: Float): Color {

    return when (angle) {
        in 180f..250f -> Color(0xFF4DB6AC)
        in 250f..290f -> Color(0xFFD16BA5)
        in 290f..320f -> Color(0xFF6FA8DC)
        else -> Color(0xFFF4D06F)
    }
}