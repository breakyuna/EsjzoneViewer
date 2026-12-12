package com.breakyuna.esjzone.ui.designsystem

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection

/** Equal touch areas with one travelling highlight. Pager offsets are read only when drawing. */
@Composable
internal fun AppPageTabs(
    labels: List<String>,
    selected: Int,
    modifier: Modifier = Modifier,
    position: (() -> Float)? = null,
    role: Role = Role.Tab,
    onSelect: (Int) -> Unit
) {
    if (labels.isEmpty()) return
    val reduced = LocalReduceMotion.current
    val offset = animateFloatAsState(
        selected.toFloat(),
        animationSpec = if (reduced || position != null) snap() else AppMotion.spatialDefault(),
        label = "PageTab"
    )
    val colors = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth().selectableGroup()
            .background(colors.surfaceContainerHigh, AppShapes.pill)
            .drawBehind {
                if (position == null && selected !in labels.indices) return@drawBehind
                val x = (if (!reduced && position != null) position() else offset.value)
                    .coerceIn(0f, labels.lastIndex.toFloat())
                val slot = size.width / labels.size
                val index = if (layoutDirection == LayoutDirection.Ltr) x else labels.lastIndex - x
                val inset = AppSpacing.xs.toPx()
                drawRoundRect(
                    color = colors.surface,
                    topLeft = Offset(index * slot + inset, inset),
                    size = Size((slot - inset * 2).coerceAtLeast(0f), (size.height - inset * 2).coerceAtLeast(0f)),
                    cornerRadius = CornerRadius(size.height / 2)
                )
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        labels.forEachIndexed { index, label ->
            val active = selected == index
            Box(
                Modifier.weight(1f).heightIn(min = AppTouchTarget.minimum).clip(AppShapes.pill)
                    .selectable(selected = active, role = role, onClick = { onSelect(index) })
                    .padding(vertical = AppSpacing.sm, horizontal = AppSpacing.xxs),
                contentAlignment = Alignment.Center
            ) {
                GlobalText(
                    label, color = if (active) colors.primary else colors.onSurfaceVariant,
                    style = if (labels.size > 4) AppTypography.labelMedium else AppTypography.labelLarge,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center
                )
            }
        }
    }
}
