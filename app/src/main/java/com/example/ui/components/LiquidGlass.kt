package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DarkCitrusBackground
import com.example.ui.theme.FreshMint
import com.example.ui.theme.SunnyOrange
import com.example.ui.theme.SunnyYellow

/**
 * Reusable Glassmorphic Card Container with Liquid Glass view styling,
 * border highlights, and bouncy press feedback animation.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    elevation: Dp = 6.dp,
    borderColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = 0.6f,
            stiffness = 400f
        ),
        label = "LiquidGlassCardScale"
    )

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f

    val glassBgBrush = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color(0xEE2D2620),
                Color(0xCC241E18)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFAFFFFFF),
                Color(0xEBFBF5ED)
            )
        )
    }

    val defaultBorderBrush = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                SunnyOrange.copy(alpha = 0.4f),
                SunnyYellow.copy(alpha = 0.2f),
                Color.White.copy(alpha = 0.1f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.White,
                SunnyYellow.copy(alpha = 0.6f),
                SunnyOrange.copy(alpha = 0.3f)
            )
        )
    }

    val borderStroke = BorderStroke(
        width = 1.5.dp,
        brush = if (borderColor != null) Brush.linearGradient(listOf(borderColor, borderColor)) else defaultBorderBrush
    )

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = SunnyOrange.copy(alpha = 0.15f),
                spotColor = SunnyYellow.copy(alpha = 0.2f)
            ),
        shape = shape,
        color = Color.Transparent,
        border = borderStroke
    ) {
        Box(
            modifier = Modifier
                .background(brush = glassBgBrush, shape = shape)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = onClick
                        )
                    } else Modifier
                )
        ) {
            content()
        }
    }
}

/**
 * Animated liquid background with soft floating ambient citrus light bubbles.
 */
@Composable
fun LiquidBackgroundGlow(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "LiquidGlowTransition")

    val pulse1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 30f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse1"
    )

    val pulse2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse2"
    )

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Top-Right Orange Liquid Warm Glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        SunnyOrange.copy(alpha = if (isDark) 0.18f else 0.12f),
                        SunnyYellow.copy(alpha = if (isDark) 0.08f else 0.06f),
                        Color.Transparent
                    ),
                    center = Offset(width * 0.85f, height * 0.12f + pulse1),
                    radius = width * 0.65f
                )
            )

            // Bottom-Left Mint Green Liquid Cooling Glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        FreshMint.copy(alpha = if (isDark) 0.15f else 0.10f),
                        SunnyYellow.copy(alpha = if (isDark) 0.06f else 0.04f),
                        Color.Transparent
                    ),
                    center = Offset(width * 0.15f - pulse2, height * 0.82f),
                    radius = width * 0.55f
                )
            )
        }

        content()
    }
}

/**
 * Liquid Glass Badge Component for status labels and counts.
 */
@Composable
fun LiquidGlassBadge(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = SunnyYellow.copy(alpha = 0.25f),
    contentColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(containerColor)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(Color.White.copy(alpha = 0.8f), containerColor)
                ),
                shape = CircleShape
            )
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        androidx.compose.material3.Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor
        )
    }
}
