package com.app.sirajmessenger.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.app.sirajmessenger.ui.theme.LocalReduceMotion
import com.app.sirajmessenger.ui.theme.LocalSirajPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object SirajMotion {
    /** Fast, crisp deceleration curve for high-frequency interactions (tabs, sheets, chips). */
    val EaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

    /** Spatial navigation curve for forward/back screen glides. */
    val NavCurve = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)

    /** Critically damped, non-bouncy spring for direct manipulation & tactile press states. */
    val CrispSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 460f,
    )

    const val TAB_ENTER_MS = 150
    const val TAB_EXIT_MS = 110
    const val PUSH_ENTER_MS = 220
    const val PUSH_EXIT_MS = 190
}

/**
 * Tactile spring press scale (GPU-only transform, critically damped, zero layout reflow).
 */
fun Modifier.sirajPressScale(
    pressedScale: Float = 0.965f,
    onClick: (() -> Unit)? = null,
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = SirajMotion.CrispSpring,
        label = "sirajPressScale",
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .then(
            if (onClick != null) {
                Modifier.clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                )
            } else {
                Modifier
            },
        )
}

/**
 * Shimmering Particle Spoiler Veil:
 * Masks ||spoiler|| text with drifting dust; tapping reveals it cleanly with tactile feedback.
 */
@Composable
fun SpoilerParticleVeil(
    secretText: String,
    textColor: Color,
    particleColor: Color,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    var revealed by remember(secretText) { mutableStateOf(false) }
    val veilAlpha by animateFloatAsState(
        targetValue = if (revealed) 0f else 1f,
        animationSpec = SirajMotion.CrispSpring,
        label = "spoilerVeilAlpha",
    )
    val infinite = rememberInfiniteTransition(label = "spoilerDust")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "spoilerPhase",
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable {
                revealed = !revealed
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            },
    ) {
        Text(
            text = secretText,
            style = MaterialTheme.typography.bodyLarge,
            color = textColor,
            modifier = Modifier
                .padding(horizontal = 4.dp, vertical = 2.dp)
                .alpha(if (revealed) 1f else 0.04f),
        )
        if (veilAlpha > 0.02f) {
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .alpha(veilAlpha),
            ) {
                drawRect(color = particleColor.copy(alpha = 0.14f))
                val count = 30
                for (i in 0 until count) {
                    val fx = ((i * 37 % 100) / 100f) * size.width
                    val fy = ((i * 53 % 100) / 100f) * size.height
                    val dx = cos(phase + i * 0.7f) * 4f
                    val dy = sin(phase * 1.3f + i * 1.1f) * 3f
                    val twinkle = 0.35f + 0.65f * ((sin(phase * 2f + i) + 1f) / 2f)
                    drawCircle(
                        color = particleColor.copy(alpha = twinkle),
                        radius = (1.5f + (i % 3) * 0.8f),
                        center = Offset(
                            (fx + dx).coerceIn(2f, (size.width - 2f).coerceAtLeast(2f)),
                            (fy + dy).coerceIn(2f, (size.height - 2f).coerceAtLeast(2f)),
                        ),
                    )
                }
            }
        }
    }
}

/**
 * Spectral Teal LAN & Nearby Discovery Sonar Radar:
 * Sweeps concentric matte rings and plots live nearby Wi-Fi LAN / Bluetooth peers.
 */
@Composable
fun LiveLanSonarRadarCanvas(
    peerCount: Int,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSirajPalette.current
    val infinite = rememberInfiniteTransition(label = "lanRadar")
    val sweepDeg by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Restart),
        label = "radarSweep",
    )
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing), RepeatMode.Restart),
        label = "radarPulse",
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(148.dp),
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val maxR = (size.minDimension / 2f) - 10.dp.toPx()

        // Crosshair axes (subtle stealth grid)
        drawLine(
            color = palette.mint.copy(alpha = 0.10f),
            start = Offset(cx - maxR, cy),
            end = Offset(cx + maxR, cy),
            strokeWidth = 1.dp.toPx(),
        )
        drawLine(
            color = palette.mint.copy(alpha = 0.10f),
            start = Offset(cx, cy - maxR),
            end = Offset(cx, cy + maxR),
            strokeWidth = 1.dp.toPx(),
        )

        // Concentric radar rings
        listOf(0.34f, 0.67f, 1f).forEach { ratio ->
            drawCircle(
                color = palette.mint.copy(alpha = 0.22f),
                radius = maxR * ratio,
                center = Offset(cx, cy),
                style = Stroke(width = 1.2.dp.toPx()),
            )
        }
        // Expanding ping wave
        drawCircle(
            color = palette.mint.copy(alpha = (1f - pulse) * 0.42f),
            radius = maxR * pulse,
            center = Offset(cx, cy),
            style = Stroke(width = 1.8.dp.toPx()),
        )
        // Rotating sonar sweep line
        val rad = sweepDeg * PI / 180.0
        val ex = cx + (cos(rad) * maxR).toFloat()
        val ey = cy + (sin(rad) * maxR).toFloat()
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(palette.mint.copy(alpha = 0.08f), palette.mint),
                start = Offset(cx, cy),
                end = Offset(ex, ey),
            ),
            start = Offset(cx, cy),
            end = Offset(ex, ey),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )
        // Center local node
        drawCircle(color = palette.mint.copy(alpha = 0.24f), radius = 12.dp.toPx(), center = Offset(cx, cy))
        drawCircle(color = palette.primary, radius = 5.5.dp.toPx(), center = Offset(cx, cy))

        // Discovered peer blips plotted radially
        val shown = peerCount.coerceIn(0, 8)
        for (i in 0 until shown) {
            val angle = (i * (360.0 / shown.coerceAtLeast(1)) + 35.0) * PI / 180.0
            val dist = maxR * (0.48f + (i % 3) * 0.16f)
            val px = cx + (cos(angle) * dist).toFloat()
            val py = cy + (sin(angle) * dist).toFloat()
            drawCircle(color = palette.mint.copy(alpha = 0.28f), radius = 11.dp.toPx(), center = Offset(px, py))
            drawCircle(color = palette.mint, radius = 4.5.dp.toPx(), center = Offset(px, py))
        }
    }
}

/**
 * Calm Breathing Voice Halo for Audio/Video Calls.
 */
@Composable
fun CallVoiceHaloCanvas(
    active: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val palette = LocalSirajPalette.current
    val infinite = rememberInfiniteTransition(label = "callHalo")
    val wave by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "callWave",
    )

    Box(modifier = modifier.size(168.dp), contentAlignment = Alignment.Center) {
        if (active) {
            Canvas(modifier = Modifier.size(168.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val baseR = 54.dp.toPx()
                val spread = 28.dp.toPx()
                listOf(wave, (wave + 0.5f) % 1f).forEach { w ->
                    drawCircle(
                        color = palette.mint.copy(alpha = (1f - w) * 0.34f),
                        radius = baseR + spread * w,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.8.dp.toPx()),
                    )
                }
            }
        }
        content()
    }
}

/**
 * Calm 3-dot animated typing indicator (respects system Reduce Motion).
 */
@Composable
fun SirajTypingDots(
    color: Color = LocalSirajPalette.current.mint,
    dotSize: Dp = 5.dp,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = LocalReduceMotion.current
    val phase = if (reduceMotion) {
        0f
    } else {
        val infinite = rememberInfiniteTransition(label = "typingDots")
        val anim by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
            label = "typingPhase",
        )
        anim
    }
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (i in 0..2) {
            val wave = if (reduceMotion) 0.7f else (0.35f + 0.65f * ((sin(phase - i * 0.9f) + 1f) / 2f))
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .graphicsLayer { alpha = wave }
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

/**
 * Calm matte shimmer skeleton for flat 52dp-avatar chat rows during loading/hydration.
 */
@Composable
fun SirajChatListSkeleton(
    count: Int = 6,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSirajPalette.current
    val reduceMotion = LocalReduceMotion.current
    val pulseAlpha = if (reduceMotion) {
        0.55f
    } else {
        val infinite = rememberInfiniteTransition(label = "chatSkeleton")
        val anim by infinite.animateFloat(
            initialValue = 0.35f,
            targetValue = 0.85f,
            animationSpec = infiniteRepeatable(tween(1050, easing = LinearEasing), RepeatMode.Reverse),
            label = "skeletonAlpha",
        )
        anim
    }
    val boneColor = palette.elevated.copy(alpha = pulseAlpha)
    Column(modifier = modifier.fillMaxWidth()) {
        repeat(count) { idx ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(13.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(boneColor),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (idx % 2 == 0) 0.45f else 0.36f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(boneColor),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (idx % 2 == 0) 0.78f else 0.64f)
                            .height(11.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(boneColor.copy(alpha = pulseAlpha * 0.75f)),
                    )
                }
                Box(
                    modifier = Modifier
                        .width(30.dp)
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(boneColor.copy(alpha = pulseAlpha * 0.7f)),
                )
            }
        }
    }
}
