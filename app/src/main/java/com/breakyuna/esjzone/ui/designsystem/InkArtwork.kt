package com.breakyuna.esjzone.ui.designsystem

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/** A subtle wash behind account and overview surfaces. Keep the middle clear for type. */
@Composable
internal fun Modifier.inkLandscape(): Modifier {
    val ink = MaterialTheme.colorScheme.primary
    val seal = MaterialTheme.colorScheme.tertiary
    return drawWithCache {
        val w = size.width
        val h = size.height
        val unit = minOf(w, h)
        val moon = Offset(w * .84f, h * .24f)
        val radius = unit * .105f
        val wash = Brush.verticalGradient(listOf(ink.copy(alpha = .09f), Color.Transparent, ink.copy(alpha = .05f)))
        val distant = Path().apply {
            moveTo(0f, h * .76f)
            cubicTo(w * .11f, h * .68f, w * .21f, h * .97f, w * .38f, h * .91f)
            cubicTo(w * .61f, h * .84f, w * .59f, h * .66f, w * .76f, h * .8f)
            cubicTo(w * .84f, h * .85f, w * .92f, h * .59f, w, h * .55f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        val near = Path().apply {
            moveTo(0f, h * .62f)
            cubicTo(w * .14f, h * .67f, w * .15f, h * .88f, w * .32f, h * .87f)
            cubicTo(w * .49f, h * .86f, w * .55f, h, w * .72f, h * .91f)
            cubicTo(w * .87f, h * .83f, w * .94f, h * .86f, w, h * .72f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        val birds = Path().apply {
            fun wing(x: Float, y: Float, r: Float) {
                moveTo(x - r, y - r * .35f)
                quadraticTo(x - r * .35f, y - r * .35f, x, y)
                quadraticTo(x + r * .4f, y - r * .65f, x + r, y - r * .65f)
            }
            wing(w * .68f, h * .19f, unit * .04f)
            wing(w * .73f, h * .24f, unit * .025f)
        }
        onDrawBehind {
            drawRect(wash)
            drawCircle(seal, radius, moon, alpha = .2f)
            drawCircle(seal, radius * 1.28f, moon, alpha = .16f, style = Stroke(.75.dp.toPx()))
            drawPath(birds, ink, alpha = .45f, style = Stroke(1.dp.toPx()))
            drawPath(distant, ink, alpha = .09f)
            drawPath(near, ink, alpha = .14f)
        }
    }
}

/** Light on the seam of a bound book. Draw inside the cover so shared bounds stay unchanged. */
internal fun Modifier.bookSpine(): Modifier = drawWithCache {
    val seam = Brush.horizontalGradient(
        0f to Color.Black.copy(alpha = .23f),
        .38f to Color.White.copy(alpha = .16f),
        .52f to Color.Black.copy(alpha = .14f),
        1f to Color.Transparent,
        endX = (size.width * .095f).coerceIn(1f, 12.dp.toPx())
    )
    onDrawWithContent {
        drawContent()
        drawRect(seam)
    }
}

/** A rising moon above the two open leaves. Only the entrance moves. */
@Composable
internal fun InkBookMark(modifier: Modifier = Modifier, animate: Boolean = true) {
    val colors = MaterialTheme.colorScheme
    val reduced = !animate || LocalReduceMotion.current
    val opening = remember(reduced) { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(opening) {
        if (!reduced) opening.animateTo(1f, AppMotion.expressiveSpec())
    }
    Box(modifier.drawWithCache {
        val w = size.width
        val h = size.height
        val leaf = Path().apply {
            moveTo(.47f * w, .45f * h)
            quadraticTo(.33f * w, .32f * h, .08f * w, .31f * h)
            lineTo(.08f * w, .72f * h)
            quadraticTo(.29f * w, .72f * h, .47f * w, .86f * h)
            close()
        }
        val page = Path().apply {
            moveTo(.47f * w, .36f * h)
            quadraticTo(.36f * w, .21f * h, .2f * w, .17f * h)
            lineTo(.2f * w, .28f * h)
            quadraticTo(.34f * w, .29f * h, .47f * w, .39f * h)
            close()
        }
        onDrawBehind {
            val t = opening.value
            drawCircle(colors.tertiary, w * .13f, Offset(.67f * w, (.34f - .15f * t) * h))
            val spread = .64f + .36f * t
            scale(spread, 1f) {
                drawPath(leaf, colors.primary)
                drawPath(page, colors.primary, alpha = .6f)
            }
            scale(-spread, 1f) { drawPath(leaf, colors.primary, alpha = .76f) }
        }
    })
}
