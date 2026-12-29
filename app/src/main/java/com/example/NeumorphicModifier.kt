package com.example

import android.graphics.BlurMaskFilter
import android.graphics.Paint
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Draws true dual-layer 3D Neumorphic shadows (top-left light highlight + bottom-right deep shadow)
 * using cached Android native Paint + BlurMaskFilter objects via drawWithCache, combined with a
 * subtle cement gradient fill and thin orange border.
 */
fun Modifier.neumorphicCard(
    cornerRadius: Dp = 18.dp,
    lightShadowColor: Color = Color(0xFF383C44),
    darkShadowColor: Color = Color(0xFF141619),
    lightOffsetX: Dp = (-4).dp,
    lightOffsetY: Dp = (-4).dp,
    lightBlurRadius: Dp = 8.dp,
    darkOffsetX: Dp = 5.dp,
    darkOffsetY: Dp = 5.dp,
    darkBlurRadius: Dp = 10.dp,
    gradientTopColor: Color = Color(0xFF2E3238),
    gradientBottomColor: Color = Color(0xFF22252A),
    borderColor: Color = Color(0xFFFF7A00),
    borderWidth: Dp = 1.dp
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .drawWithCache {
            val radiusPx = cornerRadius.toPx()
            val lightBlurPx = lightBlurRadius.toPx().coerceAtLeast(1f)
            val darkBlurPx = darkBlurRadius.toPx().coerceAtLeast(1f)
            val lightDx = lightOffsetX.toPx()
            val lightDy = lightOffsetY.toPx()
            val darkDx = darkOffsetX.toPx()
            val darkDy = darkOffsetY.toPx()

            val darkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = darkShadowColor.toArgb()
                maskFilter = BlurMaskFilter(darkBlurPx, BlurMaskFilter.Blur.NORMAL)
            }

            val lightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = lightShadowColor.toArgb()
                maskFilter = BlurMaskFilter(lightBlurPx, BlurMaskFilter.Blur.NORMAL)
            }

            onDrawBehind {
                drawIntoCanvas { canvas ->
                    val nativeCanvas = canvas.nativeCanvas
                    nativeCanvas.drawRoundRect(
                        darkDx,
                        darkDy,
                        size.width + darkDx,
                        size.height + darkDy,
                        radiusPx,
                        radiusPx,
                        darkPaint
                    )
                    nativeCanvas.drawRoundRect(
                        lightDx,
                        lightDy,
                        size.width + lightDx,
                        size.height + lightDy,
                        radiusPx,
                        radiusPx,
                        lightPaint
                    )
                }
            }
        }
        .clip(shape)
        .background(
            brush = Brush.linearGradient(
                colors = listOf(gradientTopColor, gradientBottomColor)
            ),
            shape = shape
        )
        .border(
            width = borderWidth,
            color = borderColor,
            shape = shape
        )
}
