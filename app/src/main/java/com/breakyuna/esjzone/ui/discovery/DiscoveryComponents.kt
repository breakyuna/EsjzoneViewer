package com.breakyuna.esjzone.ui.discovery

import com.breakyuna.esjzone.ui.designsystem.AppAnimatedTitle
import com.breakyuna.esjzone.ui.designsystem.AppMenuChevron
import androidx.compose.ui.semantics.selected
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.ui.graphics.graphicsLayer
import com.breakyuna.esjzone.ui.designsystem.LocalReduceMotion
import com.breakyuna.esjzone.ui.product.EmptyState
import com.breakyuna.esjzone.ui.designsystem.wideContentWidth
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import com.breakyuna.esjzone.ui.designsystem.GlobalText as Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.breakyuna.esjzone.ui.designsystem.globalStringResource as stringResource
import com.breakyuna.esjzone.R
import com.breakyuna.esjzone.novellibrary.novel.CategoryNovel
import com.breakyuna.esjzone.novellibrary.novel.CoveredNovel
import com.breakyuna.esjzone.ui.designsystem.AppMotion
import com.breakyuna.esjzone.ui.designsystem.AppShapes
import com.breakyuna.esjzone.ui.designsystem.AppSpacing
import com.breakyuna.esjzone.ui.designsystem.AppTypography
import com.breakyuna.esjzone.ui.component.AppNovelPreviewCard
import com.breakyuna.esjzone.ui.designsystem.AppShimmerPlaceholder
import com.breakyuna.esjzone.ui.designsystem.appAdultColors

/** Shared top-level chrome for Discovery destinations. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoveryTopBar(
    title: String = "",
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    modifier: Modifier = Modifier,
    titleContent: (@Composable () -> Unit)? = null
) {
    TopAppBar(
        title = {
            if (titleContent != null) {
                titleContent()
            } else {
                Text(title, style = AppTypography.titleLarge)
            }
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = com.breakyuna.esjzone.ui.designsystem.globalStringResource(R.string.reader_back))
                }
            }
        },
        actions = {
            actions()
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        ),
        modifier = modifier.wideContentWidth()
    )
}

@Composable
fun DiscoveryScaffold(
    title: String = "",
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    titleContent: (@Composable () -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        topBar = {
            DiscoveryTopBar(title = title, onBack = onBack, actions = actions, titleContent = titleContent)
        },
        containerColor = MaterialTheme.colorScheme.background,
        content = content
    )
}

/** Top bar for search destinations containing a back action and an inline search field. */
@Composable
fun DiscoverySearchTopBar(
    query: String,
    onQueryChange: (String) -> Unit,
    excluded: String,
    onExcludedChange: (String) -> Unit,
    tagRowExpanded: Boolean,
    onTagRowExpandedChange: (Boolean) -> Unit,
    onSearch: () -> Unit,
    onClear: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val reduced = LocalReduceMotion.current
    val angle = animateFloatAsState(
        if (tagRowExpanded) 45f else 0f,
        animationSpec = if (reduced) snap() else AppMotion.spatialDefault(),
        label = "ExclusionToggle"
    )
    val canSearch = remember(query, excluded) {
        buildSearchTagExpression(query, excluded).canSearch
    }
    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wideContentWidth()
                .statusBarsPadding()
                .padding(
                    start = AppSpacing.xs,
                    end = AppSpacing.md,
                    top = AppSpacing.sm,
                    bottom = AppSpacing.xs
                )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.reader_back)
                    )
                }
                DiscoverySearchField(
                    value = query,
                    onValueChange = onQueryChange,
                    onSearch = onSearch,
                    onClear = onClear,
                    searchEnabled = canSearch,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        if (tagRowExpanded) {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                        }
                        onTagRowExpandedChange(!tagRowExpanded)
                    },
                    modifier = Modifier.testTag("search-tag-toggle")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AddCircle,
                        modifier = Modifier.graphicsLayer { rotationZ = angle.value },
                        contentDescription = stringResource(R.string.search_tag_exclude),
                        tint = if (tagRowExpanded || excluded.isNotBlank()) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
            AnimatedVisibility(
                visible = tagRowExpanded,
                enter = if (reduced) androidx.compose.animation.EnterTransition.None else expandVertically(AppMotion.standardSpec()) + fadeIn(tween(AppMotion.quick)),
                exit = if (reduced) androidx.compose.animation.ExitTransition.None else shrinkVertically(AppMotion.standardSpec()) + fadeOut(tween(AppMotion.quick))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = AppSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)
                ) {
                    SearchBarSideInset(Icons.AutoMirrored.Filled.ArrowBack)
                    ExclusionSearchField(
                        value = excluded,
                        onValueChange = onExcludedChange,
                        onSearch = onSearch,
                        modifier = Modifier.weight(1f)
                    )
                    SearchBarSideInset(Icons.Outlined.AddCircle)
                }
            }
        }
    }
}

@Composable
private fun SearchBarSideInset(icon: ImageVector) {
    Box(
        modifier = Modifier
            .alpha(0f)
            .focusProperties { canFocus = false }
            .clearAndSetSemantics {}
    ) {
        IconButton(onClick = {}, modifier = Modifier.focusProperties { canFocus = false }) {
            Icon(icon, contentDescription = null)
        }
    }
}

@Composable
private fun ExclusionSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    var field by remember {
        mutableStateOf(TextFieldValue(value, TextRange(value.length)))
    }
    LaunchedEffect(value) {
        if (value != field.text) field = TextFieldValue(value, TextRange(value.length))
    }
    val invalid = remember(value) { buildSearchTagExpression("", value).invalidExcluded }
    val focusRequester = remember { FocusRequester() }
    // Focus once when the user expands the row. The saved flag survives returning
    // from another navigation entry, so re-entry never reopens the keyboard.
    var autoFocused by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!autoFocused) {
            autoFocused = true
            focusRequester.requestFocus()
        }
    }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val submit = {
        if (!invalid) {
            keyboardController?.hide()
            focusManager.clearFocus()
            onSearch()
        }
    }
    OutlinedTextField(
        value = field,
        onValueChange = { next ->
            if (next.composition != null) {
                field = next
                onValueChange(next.text)
            } else {
                val formatted = formatExclusionInput(next.text)
                val selection = TextRange(
                    mapExclusionCursor(next.text, next.selection.start),
                    mapExclusionCursor(next.text, next.selection.end)
                )
                field = TextFieldValue(formatted, selection)
                if (formatted != value) onValueChange(formatted)
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
            .testTag("search-tag-exclude"),
        singleLine = true,
        isError = invalid,
        placeholder = { Text(stringResource(R.string.search_tag_exclude)) },
        supportingText = if (invalid) {
            { Text(stringResource(R.string.search_tag_exclude_error)) }
        } else {
            null
        },
        trailingIcon = if (value.isNotEmpty()) {
            {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.clear))
                }
            }
        } else {
            null
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { submit() }),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
        ),
        shape = AppShapes.pill
    )
}

@Composable
fun DiscoveryNovelCard(
    novel: CoveredNovel,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onClick: () -> Unit
) {
    val accessibilityLabel = stringResource(R.string.forum_open_novel)
    AppNovelPreviewCard(
        novel = novel,
        compact = compact,
        showLatestChapter = compact,
        modifier = modifier.semantics {
            contentDescription = "$accessibilityLabel：${novel.name}"
            role = Role.Button
        },
        onClick = onClick
    )
}

/** A lightweight category result row; CategoryNovel has no card metadata. */
@Composable
fun DiscoveryCategoryNovelCard(
    novel: CategoryNovel,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth().clip(AppShapes.standard).background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .semantics { role = Role.Button }
            .padding(AppSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)
    ) {
        Surface(
            modifier = Modifier.size(44.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.AutoStories, contentDescription = null)
            }
        }
        Text(
            text = novel.name,
            style = AppTypography.labelLarge,
            modifier = Modifier.weight(1f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Icon(Icons.Filled.ArrowForward, contentDescription = com.breakyuna.esjzone.ui.designsystem.globalStringResource(R.string.forum_open_novel))
    }
}

@Composable
fun DiscoveryCategoryCard(
    title: String,
    isAdult: Boolean,
    index: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val adultColors = appAdultColors()
    val accessibilityLabel = stringResource(R.string.categories)
    val accent = if (isAdult) adultColors.container else when (index % 3) {
        0 -> colors.primary
        1 -> colors.tertiary
        else -> colors.secondary
    }
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().semantics {
            contentDescription = "$accessibilityLabel：$title"
            role = Role.Button
        },
        shape = AppShapes.standard,
        colors = CardDefaults.cardColors(containerColor = colors.surface)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().background(accent.copy(alpha = .07f))
                .heightIn(min = 116.dp).padding(AppSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                Text((index + 1).toString().padStart(2, '0'),
                    style = AppTypography.headlineSmall, color = if (isAdult) colors.onSurface else accent)
                if (isAdult) {
                    Text(stringResource(R.string.adult_badge), style = AppTypography.labelSmall,
                        modifier = Modifier.background(accent, AppShapes.compact)
                            .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
                        color = adultColors.content)
                } else {
                    Icon(Icons.Filled.ArrowForward, null, modifier = Modifier.size(18.dp), tint = accent)
                }
            }
            Text(title, style = AppTypography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

data class DiscoveryFilterOption(val value: Int, val label: String)

@Composable
fun DiscoveryFilterMenu(
    label: String,
    selected: DiscoveryFilterOption,
    options: List<DiscoveryFilterOption>,
    onSelected: (Int) -> Unit,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (compact) Modifier.heightIn(min = 48.dp) else Modifier)
                .clickable { expanded = true }
                .semantics {
                    contentDescription = "$label：${selected.label}"
                    role = Role.Button
                },
            shape = AppShapes.compact,
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                Modifier.padding(
                    horizontal = if (compact) AppSpacing.sm else AppSpacing.md,
                    vertical = if (compact) AppSpacing.xs else AppSpacing.sm
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        label, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        style = if (compact) MaterialTheme.typography.labelSmall else AppTypography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    AppAnimatedTitle(
                        selected.label,
                        style = if (compact) AppTypography.labelMedium else AppTypography.labelLarge
                    )
                }
                AppMenuChevron(expanded)
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                val current = option.value == selected.value
                DropdownMenuItem(
                    text = { Text(option.label, color = if (current) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface) },
                    modifier = Modifier.semantics { this.selected = current },
                    trailingIcon = { if (current) Icon(Icons.Filled.Check, null) },
                    onClick = {
                        expanded = false
                        if (!current) onSelected(option.value)
                    }
                )
            }
        }
    }
}

@Composable
fun DiscoverySearchField(
    value: String,
    onValueChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = com.breakyuna.esjzone.ui.designsystem.globalStringResource(R.string.search_placeholder),
    leadingIcon: @Composable (() -> Unit)? = null,
    searchEnabled: Boolean = value.isNotBlank()
) {
    val accessibilityLabel = stringResource(R.string.search_placeholder)
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val submitSearch = {
        if (searchEnabled) {
            keyboardController?.hide()
            focusManager.clearFocus()
            onSearch()
        }
    }
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(normalizeSearchLineBreaks(it)) },
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = accessibilityLabel
            }
            .onKeyEvent { event ->
                if ((event.key == Key.Enter || event.key == Key.NumPadEnter) && event.type == KeyEventType.KeyDown) {
                    submitSearch()
                    true
                } else {
                    false
                }
            },
        singleLine = true,
        leadingIcon = leadingIcon,
        trailingIcon = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (value.isNotEmpty()) {
                    IconButton(onClick = onClear) {
                        Icon(
                            imageVector = Icons.Filled.Clear,
                            contentDescription = stringResource(R.string.clear)
                        )
                    }
                }
                IconButton(
                    onClick = submitSearch,
                    enabled = searchEnabled,
                    modifier = Modifier.testTag("search-submit")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = stringResource(R.string.search_action),
                        modifier = Modifier.size(38.dp)
                            .background(if (searchEnabled) MaterialTheme.colorScheme.primary else Color.Transparent, AppShapes.pill)
                            .padding(AppSpacing.sm),
                        tint = if (searchEnabled) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .38f)
                    )
                }
            }
        },
        placeholder = { Text(placeholder) },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { submitSearch() }),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
        ),
        shape = AppShapes.pill
    )
}

@Composable
fun DiscoveryLoadingState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
    ) {
        repeat(3) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppShimmerPlaceholder(
                    modifier = Modifier.size(width = 88.dp, height = 120.dp),
                    shape = AppShapes.cover
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
                ) {
                    AppShimmerPlaceholder(Modifier.fillMaxWidth(0.88f).height(20.dp), shape = AppShapes.compact)
                    AppShimmerPlaceholder(Modifier.fillMaxWidth(0.62f).height(14.dp), shape = AppShapes.compact)
                    AppShimmerPlaceholder(Modifier.fillMaxWidth(0.74f).height(14.dp), shape = AppShapes.compact)
                }
            }
        }
    }
}

@Composable
fun DiscoveryEmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    onAction: (() -> Unit)? = null,
    actionLabel: String = stringResource(R.string.retry)
) {
    EmptyState(title, message, modifier, actionLabel, onAction)
}

@Composable
fun DiscoveryErrorState(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null
) {
    DiscoveryEmptyState(
        title = com.breakyuna.esjzone.ui.designsystem.globalStringResource(R.string.load_failed),
        message = message,
        modifier = modifier,
        onAction = onRetry
    )
}

@Composable
fun DiscoveryOfflineBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = AppShapes.compact
    ) {
        Text(
            text = com.breakyuna.esjzone.ui.designsystem.globalStringResource(R.string.load_network_error),
            style = AppTypography.bodySmall,
            modifier = Modifier.padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm)
        )
    }
}

/** Inline footer used by all paginated Discovery lists. */
fun LazyListScope.discoveryLoadingFooter(
    loading: Boolean,
    hasMore: Boolean,
    onRetry: (() -> Unit)? = null,
    errorMessage: String? = null
) {
    if (!hasMore && errorMessage == null) return
    item(key = "discovery-pagination-footer", contentType = "pagination") {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when {
                errorMessage != null -> {
                    Text(errorMessage, style = AppTypography.bodySmall, color = MaterialTheme.colorScheme.error)
                    if (onRetry != null) TextButton(onClick = onRetry) { Text(com.breakyuna.esjzone.ui.designsystem.globalStringResource(R.string.retry)) }
                }
                loading -> LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                else -> Text(com.breakyuna.esjzone.ui.designsystem.globalStringResource(R.string.the_end), style = AppTypography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
