package com.breakyuna.esjzone.ui.reader

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.withFrameNanos

/** The higher page is drawn last, over an opaque lower page, in either direction. */
internal fun readerFadeAlpha(offset: Float): Float = when {
    offset >= 1f -> 0f
    offset >= 0f -> 1f
    else -> (1f + offset).coerceAtLeast(0f)
}

/** Return false and release scrolling when the destination is no longer available. */
internal suspend fun PagerState.animateReaderPageTurn(
    targetPage: () -> Int?,
    durationMillis: () -> Float,
    reducedMotion: Boolean
): Boolean {
    var completed = false
    scroll {
        if (reducedMotion) {
            val target = targetPage()?.takeIf { it in 0 until pageCount } ?: return@scroll
            updateCurrentPage(target, 0f)
            completed = true
            return@scroll
        }
        var progress = 0f
        var easedProgress = 0f
        var duration = durationMillis()
        var lastFrame = withFrameNanos { it }
        while (progress < 1f) {
            val targetAvailable = withFrameNanos { frame ->
                val elapsedMillis = (frame - lastFrame) / 1_000_000f
                lastFrame = frame
                // Resolve the stable destination again after preloads shift page indices.
                val target = targetPage()?.takeIf { it in 0 until pageCount } ?: return@withFrameNanos false
                updateTargetPage(target)
                duration = minOf(duration, durationMillis())
                progress = (progress + elapsedMillis / duration).coerceAtMost(1f)
                val eased = FastOutSlowInEasing.transform(progress)
                val remaining = (target - currentPage - currentPageOffsetFraction) *
                    (layoutInfo.pageSize + layoutInfo.pageSpacing)
                scrollBy(remaining * ((eased - easedProgress) / (1f - easedProgress).coerceAtLeast(0.000001f)))
                easedProgress = eased
                if (progress == 1f) updateCurrentPage(target, 0f)
                true
            }
            if (!targetAvailable) return@scroll
        }
        completed = true
    }
    return completed
}
