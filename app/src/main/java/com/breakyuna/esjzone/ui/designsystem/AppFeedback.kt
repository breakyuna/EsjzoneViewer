package com.breakyuna.esjzone.ui.designsystem

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import com.breakyuna.esjzone.ui.designsystem.GlobalText as Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex

/** A compact feedback block for inline validation and one-off messages. */
@Composable
fun AppFeedback(
    title: String,
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(AppSpacing.lg)
            .background(MaterialTheme.colorScheme.surface, AppShapes.prominent)
            .padding(AppSpacing.xl)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(AppSpacing.md, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, style = AppTypography.titleMedium, color = appStateColors().content, textAlign = TextAlign.Center)
        Text(message, style = AppTypography.bodyMedium, color = appStateColors().contentMuted, textAlign = TextAlign.Center)
        if (actionLabel != null && onAction != null) {
            Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                Button(onClick = onAction) { Text(actionLabel) }
            }
        }
    }
}

/** Full-size loading state for data-driven destinations. */
@Composable
fun AppLoadingState(
    modifier: Modifier = Modifier.fillMaxSize(),
    message: String? = null
) {
    Box(
        modifier = modifier.semantics {
            liveRegion = LiveRegionMode.Polite
            progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
        },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
        ) {
            AppDelayedLoading {
                CircularProgressIndicator(modifier = Modifier.size(32.dp), strokeWidth = 3.dp)
            }
            message?.takeIf(String::isNotBlank)?.let {
                Text(it, style = AppTypography.bodyMedium, color = appStateColors().contentMuted)
            }
        }
    }
}

/** Small inline loading indicator for buttons, rows, and compact cards. */
@Composable
fun AppLoading(modifier: Modifier = Modifier, size: Dp = 24.dp) {
    CircularProgressIndicator(
        modifier = modifier
            .size(size)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate },
        strokeWidth = 2.5.dp
    )
}

/** Error state with an explicit retry action. */
@Composable
fun AppErrorState(
    title: String,
    message: String? = null,
    onRetry: (() -> Unit)? = null,
    retryLabel: String? = null,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Outlined.WarningAmber
) {
    AppStateMessage(
        title = title,
        message = message,
        modifier = modifier,
        icon = icon,
        actionLabel = retryLabel,
        onAction = onRetry,
        accent = appStateColors().danger
    )
}

/** Offline state that can still host cached content or a reconnect action. */
@Composable
fun AppOfflineState(
    title: String,
    message: String? = null,
    onRetry: (() -> Unit)? = null,
    retryLabel: String? = null,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Outlined.CloudOff
) {
    AppStateMessage(
        title = title,
        message = message,
        modifier = modifier,
        icon = icon,
        actionLabel = retryLabel,
        onAction = onRetry,
        accent = MaterialTheme.colorScheme.tertiary
    )
}

@Composable
private fun AppStateMessage(
    title: String,
    message: String?,
    modifier: Modifier,
    icon: ImageVector,
    actionLabel: String?,
    onAction: (() -> Unit)?,
    accent: Color = MaterialTheme.colorScheme.primary
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.xl, vertical = AppSpacing.xxxl)
            .semantics { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
    ) {
        Surface(
            modifier = Modifier.size(72.dp),
            shape = AppShapes.prominent,
            color = accent.copy(alpha = 0.12f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(28.dp))
            }
        }
        Text(title, style = AppTypography.titleMedium, color = appStateColors().content)
        message?.takeIf(String::isNotBlank)?.let {
            Text(
                text = it,
                style = AppTypography.bodyMedium,
                color = appStateColors().contentMuted,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
        if (actionLabel != null && onAction != null) {
            Button(
                onClick = onAction,
                modifier = Modifier.padding(top = AppSpacing.xs),
                shape = RoundedCornerShape(20.dp)
            ) { Text(actionLabel) }
        }
    }
}

/** Standard confirmation dialog used by destructive and account actions. */
private class DialogSnapshot(
    var title: String,
    var message: String,
    var confirmLabel: String,
    var dismissLabel: String?,
    var destructive: Boolean,
    var error: String?
)

@Composable
fun AppDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    dismissLabel: String? = null,
    onDismiss: (() -> Unit)? = null,
    destructive: Boolean = false,
    busy: Boolean = false,
    confirmEnabled: Boolean = true,
    error: String? = null
) {
    val reduced = LocalReduceMotion.current
    var keeping by remember { mutableStateOf(false) }
    if (!visible && (reduced || !keeping)) return
    val feedback = LocalHapticFeedback.current
    val reveal = remember { Animatable(if (reduced) 1f else 0f) }
    // The caller may clear the selection as soon as the operation completes.
    val snapshot = remember {
        DialogSnapshot(title, message, confirmLabel, dismissLabel, destructive, error)
    }
    if (visible) {
        snapshot.title = title
        snapshot.message = message
        snapshot.confirmLabel = confirmLabel
        snapshot.dismissLabel = dismissLabel
        snapshot.destructive = destructive
        snapshot.error = error
    }
    LaunchedEffect(visible, reduced) {
        if (visible) keeping = !reduced
        val target = if (visible) 1f else 0f
        if (reduced) reveal.snapTo(target)
        else reveal.animateTo(target, tween(if (visible) AppMotion.standard else AppMotion.quick))
        if (!visible) keeping = false
    }
    val active = visible && !busy
    val shownError = snapshot.error
    val shownDismissLabel = snapshot.dismissLabel
    AlertDialog(
        modifier = Modifier.graphicsLayer {
            alpha = reveal.value
            scaleX = .94f + .06f * reveal.value
            scaleY = scaleX
            translationY = (1f - reveal.value) * 14.dp.toPx()
        },
        onDismissRequest = { if (active) onDismissRequest() },
        title = { Text(snapshot.title, style = AppTypography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                Text(snapshot.message)
                if (shownError != null) Text(
                    shownError, color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
            }
        },
        confirmButton = {
            Button(
                enabled = active && confirmEnabled,
                colors = if (snapshot.destructive) ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ) else ButtonDefaults.buttonColors(),
                onClick = {
                    feedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onConfirm()
                }
            ) {
                if (busy && visible && !reduced) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text(snapshot.confirmLabel)
            }
        },
        dismissButton = if (shownDismissLabel != null) {
            { TextButton(enabled = active, onClick = onDismiss ?: onDismissRequest) { Text(shownDismissLabel) } }
        } else null
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBottomSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    content: @Composable () -> Unit
) {
    if (visible) {
        ModalBottomSheet(onDismissRequest = onDismissRequest) { content() }
    }
}

enum class AppSideSheetEdge {
    START,
    END
}

@Composable
fun AppSideSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    edge: AppSideSheetEdge = AppSideSheetEdge.START,
    shape: Shape = if (edge == AppSideSheetEdge.START) {
        RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp)
    } else {
        RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp)
    },
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    tonalElevation: Dp = 2.dp,
    shadowElevation: Dp = 8.dp,
    content: @Composable () -> Unit
) {
    val reduced = LocalReduceMotion.current
    AnimatedVisibility(
        visible = visible,
        enter = if (reduced) EnterTransition.None else fadeIn(AppMotion.standardSpec()),
        exit = if (reduced) ExitTransition.None else fadeOut(AppMotion.standardSpec()),
        modifier = modifier
            .fillMaxSize()
            .zIndex(10f)
    ) {
        BackHandler(enabled = visible, onBack = onDismissRequest)
        MotionContent(active = visible) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .pointerInput(onDismissRequest) {
                        detectTapGestures { onDismissRequest() }
                    }
            )

            Surface(
                modifier = Modifier
                    .align(if (edge == AppSideSheetEdge.START) Alignment.CenterStart else Alignment.CenterEnd)
                    .fillMaxHeight()
                    .fillMaxWidth(0.82f)
                    .widthIn(min = 280.dp, max = 340.dp)
                    .animateEnterExit(
                        enter = if (reduced) EnterTransition.None else slideInHorizontally(
                            animationSpec = AppMotion.expressiveSpec(),
                            initialOffsetX = { fullWidth -> if (edge == AppSideSheetEdge.START) -fullWidth else fullWidth }
                        ),
                        exit = if (reduced) ExitTransition.None else slideOutHorizontally(
                            animationSpec = AppMotion.exitSpec(),
                            targetOffsetX = { fullWidth -> if (edge == AppSideSheetEdge.START) -fullWidth else fullWidth }
                        )
                    )
                    .pointerInput(Unit) {
                        detectTapGestures { }
                    },
                shape = shape,
                color = containerColor,
                contentColor = contentColor,
                tonalElevation = tonalElevation,
                shadowElevation = shadowElevation
            ) {
                content()
            }
        }
    }
}

@Composable
fun AppSnackbarHost(hostState: SnackbarHostState, modifier: Modifier = Modifier) {
    SnackbarHost(hostState = hostState, modifier = modifier)
}

/** Stable indicator colors for synchronization status. */
val SyncStatusGreen: Color = Color(0xFF4CAF50)
val SyncStatusLightGray: Color = Color(0xFF9E9E9E)

/**
 * Visual status light for synchronization state.
 *
 * - syncing: green breathing light (alpha pulsing between 0.25f and 1.0f).
 * - isSuccess: steady green light.
 * - otherwise (failed or idle): light gray.
 */
@Composable
fun AppSyncStatusDot(
    syncing: Boolean,
    isSuccess: Boolean,
    modifier: Modifier = Modifier
) {
    val semantics = appSemanticColors()
    if (syncing) {
        BreathingSyncDot(modifier = modifier, color = semantics.success)
    } else {
        Surface(
            modifier = modifier.size(AppSpacing.sm),
            shape = CircleShape,
            color = if (isSuccess) semantics.success else MaterialTheme.colorScheme.outline
        ) {}
    }
}

@Composable
private fun BreathingSyncDot(
    modifier: Modifier = Modifier,
    color: Color = appSemanticColors().success
) {
    val alpha by (if (rememberMotionActive()) {
        val infiniteTransition = rememberInfiniteTransition(label = "SyncBreathingLight")
        infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = AppMotion.breathing, easing = AppMotion.standardEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "SyncBreathingAlpha"
        )
    } else androidx.compose.runtime.rememberUpdatedState(1f))
    Surface(
        modifier = modifier
            .size(AppSpacing.sm)
            .graphicsLayer { this.alpha = alpha },
        shape = CircleShape,
        color = color
    ) {}
}

/** Delay transient loaders while retaining the host's progress semantics. */
@Composable
fun AppDelayedLoading(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val reduced = LocalReduceMotion.current
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(AppMotion.loadingDelay); visible = true }
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = if (reduced) EnterTransition.None else fadeIn(tween(AppMotion.quick)),
        exit = if (reduced) ExitTransition.None else fadeOut(tween(AppMotion.quick))
    ) { content() }
}
