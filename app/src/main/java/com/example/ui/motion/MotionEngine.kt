package com.example.ui.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.NovaMint
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.QuantumViolet
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * GSAP-inspired easing curves translated natively for 60/120fps Jetpack Compose choreography.
 */
object GsapEase {
    val Power3Out = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1.0f)
    val Power4Out = CubicBezierEasing(0.165f, 0.84f, 0.44f, 1.0f)
    val ExpoOut = CubicBezierEasing(0.16f, 1.0f, 0.3f, 1.0f)
    val BackOut = CubicBezierEasing(0.175f, 0.885f, 0.32f, 1.275f)
    val CircOut = CubicBezierEasing(0.075f, 0.82f, 0.165f, 1.0f)
    val ElasticSpring = spring<Float>(
        dampingRatio = 0.62f,
        stiffness = Spring.StiffnessMediumLow
    )
    val TactileSpring = spring<Float>(
        dampingRatio = 0.58f,
        stiffness = Spring.StiffnessMedium
    )
}

/**
 * Modifier replicating `gsap.from(el, { y, opacity: 0, scale: 0.94, stagger, ease: "power3.out" })`.
 */
@Composable
fun Modifier.gsapStaggerEntrance(
    index: Int,
    trigger: Any = Unit,
    baseDelayMs: Long = 30L,
    staggerStepMs: Long = 48L,
    slideOffsetPx: Float = 44f
): Modifier {
    val progress = remember(trigger, index) { Animatable(0f) }
    LaunchedEffect(trigger, index) {
        delay(baseDelayMs + (index.coerceAtMost(10) * staggerStepMs))
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 520, easing = GsapEase.ExpoOut)
        )
    }
    val value = progress.value
    return this.graphicsLayer {
        alpha = value.coerceIn(0f, 1f)
        translationY = (1f - value) * slideOffsetPx
        val scale = 0.95f + (0.05f * value)
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Continuous futuristic cyber-grid canvas with drifting plasma orbs & subtle scanline lattice.
 */
@Composable
fun CyberGridBackground(
    modifier: Modifier = Modifier,
    intensity: Float = 1f
) {
    val infiniteTransition = rememberInfiniteTransition(label = "cyber_grid_bg")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_phase"
    )
    val gridDrift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "grid_drift"
    )

    Canvas(modifier = modifier.fillMaxSize().background(ObsidianVoid)) {
        val w = size.width
        val h = size.height

        // Ambient drifting plasma orb 1 (Cyan)
        val orb1Center = Offset(
            x = w * (0.2f + 0.14f * cos(phase)),
            y = h * (0.14f + 0.08f * sin(phase * 0.8f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    ElectricCyan.copy(alpha = 0.14f * intensity),
                    Color.Transparent
                ),
                center = orb1Center,
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = orb1Center
        )

        // Ambient drifting plasma orb 2 (Violet)
        val orb2Center = Offset(
            x = w * (0.86f - 0.12f * sin(phase * 0.7f)),
            y = h * (0.42f + 0.12f * cos(phase))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    QuantumViolet.copy(alpha = 0.14f * intensity),
                    Color.Transparent
                ),
                center = orb2Center,
                radius = w * 0.78f
            ),
            radius = w * 0.78f,
            center = orb2Center
        )

        // Ambient bottom mint glow
        val orb3Center = Offset(
            x = w * (0.35f + 0.2f * cos(phase + 2f)),
            y = h * 0.94f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    NovaMint.copy(alpha = 0.06f * intensity),
                    Color.Transparent
                ),
                center = orb3Center,
                radius = w * 0.6f
            ),
            radius = w * 0.6f,
            center = orb3Center
        )

        // Precision cyber grid lines with gentle vertical drift
        val cell = 42.dp.toPx()
        val yOffset = gridDrift * cell
        val gridColor = ElectricCyan.copy(alpha = 0.032f * intensity)
        var x = 0f
        while (x <= w) {
            drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
            x += cell
        }
        var y = -cell + yOffset
        while (y <= h) {
            drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
            y += cell
        }
    }
}

/**
 * Tactile glassmorphic card with subtle holographic rim gradient and elastic spring press feedback.
 */
@Composable
fun HolographicGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    accentColor: Color = ElectricCyan,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 16.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.97f else 1f,
        animationSpec = GsapEase.TactileSpring,
        label = "card_press_scale"
    )

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            accentColor.copy(alpha = 0.32f),
            HairlineBorder.copy(alpha = 0.6f),
            QuantumViolet.copy(alpha = 0.22f)
        )
    )

    val surfaceMod = modifier
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clip(shape)
        .border(BorderStroke(1.dp, borderBrush), shape)
        .let { base ->
            if (onClick != null) {
                base.clickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = accentColor.copy(alpha = 0.25f)),
                    onClick = onClick
                )
            } else base
        }

    Surface(
        modifier = surfaceMod,
        shape = shape,
        color = ObsidianCard.copy(alpha = 0.86f),
        tonalElevation = 2.dp
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.045f),
                            Color.Transparent
                        )
                    )
                )
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * GSAP-style rolling number counter (`gsap.to(obj, { val: target, snap: { val: 1 } })`).
 */
@Composable
fun KineticCounter(
    targetValue: Int,
    style: TextStyle,
    color: Color,
    suffix: String = "",
    durationMs: Int = 720,
    modifier: Modifier = Modifier
) {
    val animatedValue by animateIntAsState(
        targetValue = targetValue,
        animationSpec = tween(durationMillis = durationMs, easing = GsapEase.Power4Out),
        label = "kinetic_counter"
    )
    Text(
        text = "$animatedValue$suffix",
        style = style,
        color = color,
        modifier = modifier
    )
}

/**
 * Animated progress bar with glowing gradient sweep.
 */
@Composable
fun GlowingProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 7.dp,
    startColor: Color = ElectricCyan,
    endColor: Color = QuantumViolet
) {
    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = tween(durationMillis = 820, easing = GsapEase.ExpoOut),
        label = "glow_progress"
    )
    val trackColor = Color(0xFF1A2640)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(height))
    ) {
        drawRoundRect(
            color = trackColor,
            cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
        )
        val fillWidth = size.width * animatedProgress
        if (fillWidth > 0f) {
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(startColor, endColor)),
                size = Size(fillWidth, size.height),
                cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
            )
            // Leading glow pip
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = size.height * 0.36f,
                center = Offset((fillWidth - size.height * 0.4f).coerceAtLeast(size.height * 0.36f), size.height / 2f)
            )
        }
    }
}

/**
 * Circular glowing progress ring for semester mastery indicators.
 */
@Composable
fun OrbitalProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 4.dp,
    accentColor: Color = ElectricCyan
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 850, easing = GsapEase.ExpoOut),
        label = "orbital_ring"
    )
    val trackColor = Color(0xFF1E2B46)
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = strokeWidth.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
        drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            style = stroke
        )
        drawArc(
            brush = Brush.sweepGradient(
                listOf(accentColor, QuantumViolet, accentColor)
            ),
            startAngle = -90f,
            sweepAngle = animatedProgress * 360f,
            useCenter = false,
            style = stroke
        )
    }
}

/**
 * Subtle rotating orbital ring decoration for hero login and banners.
 */
@Composable
fun OrbitalHaloCanvas(
    modifier: Modifier = Modifier,
    ringColor: Color = ElectricCyan
) {
    val infinite = rememberInfiniteTransition(label = "orbital_halo")
    val rotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "halo_rot"
    )
    Canvas(
        modifier = modifier.graphicsLayer { rotationZ = rotation }
    ) {
        val r = size.minDimension / 2f
        val dash = PathEffect.dashPathEffect(floatArrayOf(18f, 14f), 0f)
        drawCircle(
            color = ringColor.copy(alpha = 0.28f),
            radius = r * 0.94f,
            style = Stroke(width = 2f, pathEffect = dash)
        )
        drawCircle(
            color = QuantumViolet.copy(alpha = 0.2f),
            radius = r * 0.78f,
            style = Stroke(width = 1.5f)
        )
        val dotOffset = Offset(center.x + r * 0.94f, center.y)
        drawCircle(color = ringColor, radius = 5f, center = dotOffset)
    }
}
