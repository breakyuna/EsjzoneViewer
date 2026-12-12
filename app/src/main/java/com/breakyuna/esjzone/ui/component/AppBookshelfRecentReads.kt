package com.breakyuna.esjzone.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.breakyuna.esjzone.R
import com.breakyuna.esjzone.database.entity.BookshelfEntry
import com.breakyuna.esjzone.database.entity.LocalReadingActivity
import com.breakyuna.esjzone.ui.designsystem.AppShapes
import com.breakyuna.esjzone.ui.designsystem.AppSpacing
import com.breakyuna.esjzone.ui.designsystem.AppTypography
import com.breakyuna.esjzone.ui.designsystem.GlobalText as Text
import com.breakyuna.esjzone.ui.designsystem.globalStringResource as stringResource
import com.breakyuna.esjzone.ui.designsystem.inkLandscape
import com.breakyuna.esjzone.ui.designsystem.appUsesWideLayout
import com.breakyuna.esjzone.ui.navigation.rememberNovelCoverSource
import com.breakyuna.esjzone.ui.page.fullBookProgress
import kotlin.math.roundToInt

@Composable
internal fun AppBookshelfRecentReads(
    books: List<BookshelfEntry>,
    activityFor: (BookshelfEntry) -> LocalReadingActivity?,
    onBookClick: (BookshelfEntry) -> Unit,
    modifier: Modifier = Modifier,
    coverMemory: BookshelfCoverMemory? = null
) {
    if (books.isEmpty()) return
    val fraction = when {
        books.size == 1 -> 1f
        appUsesWideLayout() -> .44f
        else -> .87f
    }
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth()) {
        AppSectionTitle(stringResource(R.string.bookshelf_sort_recent_read))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
            itemsIndexed(books, key = { _, book -> book.bookKey }) { rank, entry ->
                val rankLabel = stringResource(R.string.bookshelf_recent_rank, rank + 1)
                val presentation = rememberBookshelfCover(entry, coverMemory)
                val cover = presentation.source
                val transition = rememberNovelCoverSource(entry.url, cover.url, cover.state,
                    cachedImage = presentation.initialImage)
                val title = entry.title.ifBlank { stringResource(R.string.download_unknown_novel) }
                val activity = activityFor(entry)
                Row(
                    Modifier.fillParentMaxWidth(fraction).clip(AppShapes.prominent)
                        .background(colors.surface).inkLandscape()
                        .semantics { stateDescription = rankLabel }
                        .clickable(role = Role.Button) { transition.open { onBookClick(entry) } }
                        .padding(AppSpacing.lg),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.lg)
                ) {
                    AppNovelCover(
                        coverUrl = cover.url,
                        onImageLoaded = {
                            presentation.onImageLoaded(it)
                            transition.onImageLoaded(it)
                        },
                        initialImage = transition.initialImage,
                        coverState = cover.state,
                        title = title,
                        modifier = Modifier.then(transition.modifier).size(76.dp, 108.dp),
                        isAdult = entry.isAdult
                    )
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                        Text(title, style = AppTypography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        if (activity != null) {
                            val rawProgress = activity.bookProgress?.takeIf { it.isFinite() } ?: fullBookProgress(
                                activity.chapterIndex, activity.totalChapters, activity.chapterProgress
                            )
                            val progress = if (rawProgress.isFinite()) rawProgress.coerceIn(0f, 1f) else 0f
                            Text(activity.chapterName, style = AppTypography.bodySmall, color = colors.onSurfaceVariant,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                            Text(stringResource(R.string.reader_book_progress_percent, (progress * 100).roundToInt()),
                                style = AppTypography.labelMedium, color = colors.primary)
                        }
                    }
                }
            }
        }
    }
}
