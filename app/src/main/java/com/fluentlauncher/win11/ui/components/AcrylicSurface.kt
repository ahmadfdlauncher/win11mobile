package com.fluentlauncher.win11.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.roundToInt

data class AcrylicBackdropData(
    val blurredBitmap: ImageBitmap? = null,
    val rootSize: IntSize = IntSize.Zero,
    val isDarkGlass: Boolean = true,
    val baseOpacity: Float = 0.22f
)

val LocalAcrylicBackdrop = compositionLocalOf { AcrylicBackdropData() }

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AcrylicSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    tintOverride: Color? = null,
    opacityBoost: Float = 0f,
    interactive: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val backdrop = LocalAcrylicBackdrop.current
    val shape = RoundedCornerShape(cornerRadius)
    var rootOffset by remember { mutableStateOf(Offset.Zero) }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (interactive && isPressed) 0.965f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "fluentPressScale"
    )

    val effectiveOpacity = (backdrop.baseOpacity + opacityBoost).coerceIn(0.08f, 0.85f)
    val baseTint = tintOverride ?: if (backdrop.isDarkGlass) {
        Color(0xFF1E2636).copy(alpha = effectiveOpacity + 0.16f)
    } else {
        Color(0xFFF6FAFF).copy(alpha = effectiveOpacity + 0.34f)
    }

    val specularBrush = if (backdrop.isDarkGlass) {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.11f),
                Color.White.copy(alpha = 0.02f),
                Color.Transparent
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.38f),
                Color.White.copy(alpha = 0.12f),
                Color.Transparent
            )
        )
    }

    val borderBrush = if (backdrop.isDarkGlass) {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.30f),
                Color.White.copy(alpha = 0.10f),
                Color.White.copy(alpha = 0.18f)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.82f),
                Color.White.copy(alpha = 0.35f),
                Color(0xFF8AA4C8).copy(alpha = 0.28f)
            )
        )
    }

    val clickModifier = if (onClick != null || onLongClick != null) {
        Modifier.combinedClickable(
            interactionSource = interactionSource,
            indication = ripple(
                bounded = true,
                color = if (backdrop.isDarkGlass) Color.White.copy(alpha = 0.35f) else Color(0xFF0078D4)
            ),
            onClick = { onClick?.invoke() },
            onLongClick = onLongClick
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onGloballyPositioned { coords ->
                rootOffset = coords.positionInRoot()
            }
            .clip(shape)
            .drawBehind {
                val blurred = backdrop.blurredBitmap
                val rootW = backdrop.rootSize.width
                val rootH = backdrop.rootSize.height

                if (blurred != null && rootW > 0 && rootH > 0) {
                    val imgW = blurred.width.toFloat()
                    val imgH = blurred.height.toFloat()
                    val fillScale = max(rootW / imgW, rootH / imgH)
                    val scaledW = (imgW * fillScale).roundToInt()
                    val scaledH = (imgH * fillScale).roundToInt()
                    val cropOffsetX = (rootW - scaledW) / 2
                    val cropOffsetY = (rootH - scaledH) / 2

                    drawImage(
                        image = blurred,
                        dstOffset = IntOffset(
                            x = cropOffsetX - rootOffset.x.roundToInt(),
                            y = cropOffsetY - rootOffset.y.roundToInt()
                        ),
                        dstSize = IntSize(scaledW, scaledH)
                    )
                }
            }
            .background(baseTint)
            .background(specularBrush)
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .then(clickModifier),
        content = content
    )
}
