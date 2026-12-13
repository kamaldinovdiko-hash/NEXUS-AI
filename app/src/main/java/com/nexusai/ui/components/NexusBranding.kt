package com.nexusai.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexusai.ui.theme.NexusPalette

@Composable
fun NexusLogoMark(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier.semantics {
            contentDescription = "Логотип NEXUS AI"
        }
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension * 0.42f

        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(NexusPalette.Cyan, NexusPalette.Violet),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            ),
            radius = radius,
            center = center,
            style = Stroke(width = size.minDimension * 0.055f)
        )

        rotate(degrees = 45f, pivot = center) {
            val diamondSize = size.minDimension * 0.38f

            drawRoundRect(
                color = NexusPalette.Violet,
                topLeft = Offset(
                    center.x - diamondSize / 2f,
                    center.y - diamondSize / 2f
                ),
                size = Size(diamondSize, diamondSize),
                cornerRadius = CornerRadius(size.minDimension * 0.04f),
                style = Stroke(width = size.minDimension * 0.045f)
            )
        }

        drawCircle(
            color = Color.White,
            center = center,
            radius = size.minDimension * 0.055f
        )
    }
}

@Composable
fun CoreOrb(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "nexus-core")

    val pulse by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 2_100,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "core-pulse"
    )

    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 18_000,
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
            val radius = size.minDimension * 0.43f
            val glowRadius = size.minDimension * 0.68f
            val arcDiameter = radius * 1.62f
            val arcTopLeft = Offset(
                center.x - arcDiameter / 2f,
                center.y - arcDiameter / 2f
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NexusPalette.Cyan.copy(alpha = 0.17f),
                        NexusPalette.Violet.copy(alpha = 0.09f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = glowRadius
                ),
                center = center,
                radius = glowRadius
            )

            drawCircle(
                color = NexusPalette.Cyan.copy(alpha = 0.16f),
                radius = radius * 1.06f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )

            drawCircle(
                color = NexusPalette.Violet.copy(alpha = 0.28f),
                radius = radius * 0.87f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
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
                    radius = 2.5.dp.toPx()
                )
            }

            rotate(degrees = -rotation * 0.62f, pivot = center) {
                drawArc(
                    color = NexusPalette.Violet.copy(alpha = 0.85f),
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

        Box(
            modifier = Modifier
                .fillMaxSize(0.54f)
                .graphicsLayer {
                    scaleX = pulse
                    scaleY = pulse
                }
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF29305C),
                            Color(0xFF161B35),
                            Color(0xFF0D1121)
                        )
                    ),
                    shape = CircleShape
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            NexusPalette.Cyan.copy(alpha = 0.75f),
                            NexusPalette.Violet.copy(alpha = 0.75f)
                        )
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "N",
                color = Color.White,
                fontSize = 49.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = (-3).sp
            )
        }
    }
}
