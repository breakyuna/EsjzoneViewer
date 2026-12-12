package com.breakyuna.esjzone.ui.page

import androidx.compose.animation.core.animate
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.breakyuna.esjzone.ui.designsystem.AppMotion
import com.breakyuna.esjzone.ui.designsystem.LocalReduceMotion
import com.breakyuna.esjzone.ui.designsystem.MotionContent
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** Only the header owns this gesture. Sliders and the pager keep their pointer streams. */
@Composable
internal fun ReaderSheetSurface(
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier,
    content: @Composable (header: Modifier) -> Unit
) {
    val scope = rememberCoroutineScope()
    val dismiss by rememberUpdatedState(onDismiss)
    val reduced = LocalReduceMotion.current
    val feedback = LocalHapticFeedback.current
    val handle = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .38f)
    var height by remember { mutableFloatStateOf(0f) }
    var travel by remember { mutableFloatStateOf(0f) }
    var wasVisible by remember { mutableStateOf(visible) }
    if (visible && !wasVisible) travel = 0f
    wasVisible = visible
    val header = Modifier.drawBehind {
        val y = 5.dp.toPx()
        val half = 16.dp.toPx()
        drawLine(handle, Offset(center.x - half, y), Offset(center.x + half, y),
            strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
    }.pointerInput(visible, reduced, feedback) {
        if (!visible) return@pointerInput
        val velocity = VelocityTracker()
        var settle: Job? = null
        var seeded = false
        fun restore() {
            if (reduced) travel = 0f
            else settle = scope.launch {
                animate(travel, 0f, animationSpec = AppMotion.effectsSlow()) { value, _ -> travel = value }
            }
        }
        try {
            detectVerticalDragGestures(
                onDragStart = {
                    settle?.cancel()
                    velocity.resetTracking()
                    seeded = false
                },
                onVerticalDrag = { change, delta ->
                    val previous = travel
                    travel = (travel + delta).coerceIn(0f, height)
                    // Track displacement because the header moves with the finger.
                    if (!seeded) {
                        velocity.addPosition(change.previousUptimeMillis, Offset(0f, previous))
                        seeded = true
                    }
                    velocity.addPosition(change.uptimeMillis, Offset(0f, travel))
                },
                onDragEnd = {
                    val fast = travel >= 24.dp.toPx() && velocity.calculateVelocity().y > 900.dp.toPx()
                    if (height > 0f && (fast || travel >= minOf(96.dp.toPx(), height * .36f))) {
                        feedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        dismiss()
                    } else restore()
                },
                onDragCancel = { restore() }
            )
        } finally {
            settle?.cancel()
        }
    }.padding(top = 12.dp)
    Surface(
        modifier = modifier.onSizeChanged { height = it.height.toFloat() }
            .offset { IntOffset(0, travel.roundToInt()) },
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        MotionContent(active = visible) { content(header) }
    }
}
