package com.iqbalansyori.shaum.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.iqbalansyori.shaum.presentation.theme.ShaumColors

/**
 * Recreates the layered hill silhouette + top gold wash seen behind the Home
 * mockup: two SVG hill paths (viewBox 0 0 1000 100, non-uniform stretch) plus
 * a soft primary-color gradient wash at the top and a fade to background at
 * the bottom of the hill band.
 */
@Composable
fun HillBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        drawTopWash()
        drawHill(
            points = BACK_HILL_POINTS,
            color = ShaumColors.Secondary,
            alpha = 0.3f * 0.2f, // text-secondary/20 fill-current opacity-30
            bandTop = 0.30f,
            bandBottom = 0.30f + 0.32f
        )
        drawHill(
            points = FRONT_HILL_POINTS,
            color = ShaumColors.Secondary,
            alpha = 0.5f, // text-secondary fill-current opacity-50
            bandTop = 0.55f,
            bandBottom = 0.55f + 0.40f
        )
        drawBottomFade()
    }
}

/** Points from `M0 100 L0 80 L150 40 L300 85 L500 20 L750 90 L850 40 L1000 70 L1000 100 Z` */
private val BACK_HILL_POINTS = listOf(
    0f to 100f,
    0f to 80f,
    150f to 40f,
    300f to 85f,
    500f to 20f,
    750f to 90f,
    850f to 40f,
    1000f to 70f,
    1000f to 100f
)

/** Points from `M0 100 L0 70 L200 30 L400 80 L600 40 L800 90 L1000 60 L1000 100 Z` */
private val FRONT_HILL_POINTS = listOf(
    0f to 100f,
    0f to 70f,
    200f to 30f,
    400f to 80f,
    600f to 40f,
    800f to 90f,
    1000f to 60f,
    1000f to 100f
)

private fun DrawScope.drawTopWash() {
    val height = size.height * 0.5f // top-0 w-full h-[600px] band, approximated as top half
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                ShaumColors.Primary.copy(alpha = 0.05f),
                ShaumColors.Primary.copy(alpha = 0f)
            ),
            startY = 0f,
            endY = height
        ),
        topLeft = Offset(0f, 0f),
        size = Size(size.width, height)
    )
}

private fun DrawScope.drawBottomFade() {
    val bandHeight = size.height * 0.2f
    val top = size.height - bandHeight
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                ShaumColors.Background.copy(alpha = 0f),
                ShaumColors.Background
            ),
            startY = top,
            endY = size.height
        ),
        topLeft = Offset(0f, top),
        size = Size(size.width, bandHeight)
    )
}

/**
 * Draws one hill silhouette. [points] are in the original 0..1000 (x) / 0..100 (y)
 * SVG viewBox space; they are stretched independently on x and y (matching the
 * mockup's `preserveAspectRatio="none"`) into the vertical band described by
 * [bandTop]..[bandBottom] (fractions of the canvas height).
 */
private fun DrawScope.drawHill(
    points: List<Pair<Float, Float>>,
    color: androidx.compose.ui.graphics.Color,
    alpha: Float,
    bandTop: Float,
    bandBottom: Float
) {
    val bandHeightPx = size.height * (bandBottom - bandTop)
    val bandTopPx = size.height * bandTop
    val scaleX = size.width / 1000f
    val scaleY = bandHeightPx / 100f

    val path = Path().apply {
        points.forEachIndexed { index, (x, y) ->
            val px = x * scaleX
            val py = bandTopPx + y * scaleY
            if (index == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
    drawPath(path = path, color = color, alpha = alpha)
}
