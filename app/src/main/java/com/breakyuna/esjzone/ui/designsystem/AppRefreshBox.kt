package com.breakyuna.esjzone.ui.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AppRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val state = rememberPullToRefreshState()
    val reduced = LocalReduceMotion.current
    val motionActive = rememberMotionActive()
    val feedback = LocalHapticFeedback.current
    val ink = MaterialTheme.colorScheme.primary
    Box(
        modifier
            .clipToBounds()
            .pullToRefresh(
                isRefreshing = isRefreshing,
                state = state,
                enabled = enabled,
                onRefresh = {
                    if (enabled && !isRefreshing) {
                        feedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onRefresh()
                    }
                }
            )
    ) {
        content()
        if (isRefreshing || (enabled && state.distanceFraction > 0f)) {
            Box(
                Modifier.align(Alignment.TopCenter).size(46.dp)
                    .then(
                        if (isRefreshing) {
                            Modifier.semantics {
                                progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
                            }
                        } else Modifier
                    )
                    .graphicsLayer {
                        val pull = state.distanceFraction.coerceIn(0f, 1f)
                        alpha = if (isRefreshing) 1f else pull
                        translationY = if (reduced) 10.dp.toPx() else
                            (state.distanceFraction.coerceAtMost(1.35f) * 56f - 46f).dp.toPx()
                        shape = CircleShape
                        shadowElevation = 6.dp.toPx()
                    }
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                InkBookMark(Modifier.size(24.dp), animate = false)
                if (isRefreshing && motionActive) {
                    CircularProgressIndicator(Modifier.size(40.dp), color = ink, strokeWidth = 2.dp)
                } else {
                    Canvas(Modifier.size(40.dp)) {
                        val progress = if (isRefreshing) 1f else state.distanceFraction.coerceIn(0f, 1f)
                        drawArc(ink, -90f, 360f * progress, false,
                            style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
                    }
                }
            }
        }
    }
}
