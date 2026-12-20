package com.nexusai.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.nexusai.R
import com.nexusai.ui.theme.NexusPalette

@Composable
fun NexusLogoMark(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.nexus_logo),
        contentDescription = "Логотип NEXUS AI",
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}

@Composable
fun CoreOrb(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "nexus-core")

    val pulse by transition.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 2_400,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "core-pulse"
    )

    val glow by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 2_400,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "core-glow"
    )

    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 9_000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "core-orbit"
    )

    Box(
        modifier = modifier.semantics {
            contentDescription = "NEXUS CORE — декоративная анимация"
        },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val glowRadius = size.minDimension * 0.5f
            val arcDiameter = size.minDimension * 0.92f
            val arcTopLeft = Offset(
                center.x - arcDiameter / 2f,
                center.y - arcDiameter / 2f
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NexusPalette.Violet.copy(alpha = 0.16f * glow),
                        NexusPalette.Cyan.copy(alpha = 0.06f * glow),
                        Color.Transparent
                    ),
                    center = center,
                    radius = glowRadius
                ),
                center = center,
                radius = glowRadius
            )

            rotate(degrees = rotation, pivot = center) {
                drawArc(
                    color = NexusPalette.Cyan.copy(alpha = 0.95f),
                    startAngle = 205f,
                    sweepAngle = 104f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = Size(arcDiameter, arcDiameter),
                    style = Stroke(
                        width = 2.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                )

                drawCircle(
                    color = NexusPalette.Cyan,
                    center = Offset(center.x, center.y - arcDiameter / 2f),
                    radius = 3.dp.toPx()
                )
            }

            rotate(degrees = -rotation * 0.62f, pivot = center) {
                drawArc(
                    color = NexusPalette.Violet.copy(alpha = 0.9f),
                    startAngle = 28f,
                    sweepAngle = 72f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = Size(arcDiameter, arcDiameter),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                )
            }
        }

        Image(
            painter = painterResource(id = R.drawable.nexus_logo),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize(0.84f)
                .graphicsLayer {
                    scaleX = pulse
                    scaleY = pulse
                    alpha = glow
                }
        )
    }
}
