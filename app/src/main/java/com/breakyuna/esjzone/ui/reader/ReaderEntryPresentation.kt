package com.breakyuna.esjzone.ui.reader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.breakyuna.esjzone.ui.designsystem.AppMotion
import com.breakyuna.esjzone.ui.designsystem.LocalReduceMotion
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.breakyuna.esjzone.R
import com.breakyuna.esjzone.ui.designsystem.globalStringResource as stringResource

/** Keep measuring the hidden body so exact text-line restoration can finish. */
@Composable
internal fun ReaderEntryPresentation(
    contentVisible: Boolean,
    background: Color,
    backgroundPainter: Painter?,
    transparency: Float,
    loadingDescription: String,
    animateReveal: Boolean = true,
    onRetryPosition: (() -> Unit)? = null,
    cropX: Float = 0.5f,
    cropY: Float = 0.5f,
    content: @Composable () -> Unit
) {
    // Freeze the first frame's backdrop too: asynchronous image loading must
    // not replace the loading canvas halfway through the navigation animation.
    val initialBackground = remember { background }
    val initialPainter = remember { backgroundPainter }
    val initialAppearance = remember {
        ReaderImageBackground(transparency = transparency, cropX = cropX, cropY = cropY)
    }
    val reduced = LocalReduceMotion.current
    val contentAlpha = animateFloatAsState(
        if (contentVisible) 1f else 0f,
        // Re-hide immediately during a new positioning pass; skip secondary fade when ready during slide-in.
        animationSpec = if (!contentVisible || !animateReveal || reduced) snap()
            else tween(AppMotion.quick, easing = AppMotion.standardEasing),
        label = "ReaderEntryContent"
    )
    var showSpinner by remember { mutableStateOf(false) }
    LaunchedEffect(contentVisible, onRetryPosition) {
        if (contentVisible || onRetryPosition != null) {
            showSpinner = false
        } else {
            delay(AppMotion.loadingDelay)
            showSpinner = true
        }
    }
    // Keep the frozen backdrop only while revealing the live reader. Once it is
    // opaque, ReaderShell owns its background, including during navigation out.
    val revealingContent by remember { derivedStateOf { contentAlpha.value < 1f } }
    val revealBackdrop = if (contentVisible && revealingContent)
        Modifier.readerBackdrop(initialBackground, initialPainter, initialAppearance) else Modifier
    Box(Modifier.fillMaxSize().then(revealBackdrop)) {
        Box(Modifier.fillMaxSize()
            .graphicsLayer { alpha = contentAlpha.value }
            .then(if (contentVisible) Modifier else Modifier.clearAndSetSemantics { })
        ) { content() }
        if (!contentVisible) {
            Box(Modifier.fillMaxSize()
                .readerBackdrop(initialBackground, initialPainter, initialAppearance)
                .testTag("reader-entry-loading"), contentAlignment = Alignment.Center
            ) {
                // A sibling blocker lets the foreground retry button receive its
                // own pointer events while the hidden reader remains inaccessible.
                Box(Modifier.fillMaxSize().pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
                    }
                })
                if (onRetryPosition != null) {
                    Surface {
                        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(stringResource(R.string.reader_restore_position_failed))
                            TextButton(onClick = onRetryPosition, modifier = Modifier.testTag("reader-position-retry")) {
                                Text(stringResource(R.string.retry))
                            }
                        }
                    }
                } else {
                    AnimatedVisibility(
                        visible = showSpinner,
                        enter = fadeIn(tween(AppMotion.quick)),
                        exit = fadeOut(tween(AppMotion.quick))
                    ) {
                        CircularProgressIndicator(
                            Modifier.semantics { contentDescription = loadingDescription },
                            strokeWidth = 2.5.dp
                        )
                    }
                }
            }
        }
    }
}
