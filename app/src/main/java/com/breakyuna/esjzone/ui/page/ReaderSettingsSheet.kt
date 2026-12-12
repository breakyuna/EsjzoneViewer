package com.breakyuna.esjzone.ui.page

import com.breakyuna.esjzone.ui.designsystem.AppDialog
import com.breakyuna.esjzone.ui.designsystem.LocalReduceMotion
import androidx.compose.material.icons.automirrored.filled.MenuBook
import com.breakyuna.esjzone.ui.designsystem.AppPageTabs
import com.breakyuna.esjzone.ui.reader.ReaderChromeMotion
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import com.breakyuna.esjzone.ui.designsystem.globalStringResource as stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.breakyuna.esjzone.R
import com.breakyuna.esjzone.ui.designsystem.AppShapes
import com.breakyuna.esjzone.ui.designsystem.AppSpacing
import com.breakyuna.esjzone.ui.designsystem.GlobalText as Text
import com.breakyuna.esjzone.ui.reader.*
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
internal fun ReaderSettingsSheet(
    visible: Boolean,
    settings: ReaderSettings,
    onSettingsChange: (ReaderSettings) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    customImageAvailable: Boolean? = false,
    onConfigureImage: () -> Unit = {},
    systemThemeSelected: Boolean = true,
    onFollowSystemTheme: () -> Unit = {},
    nameReplaceSettings: ReaderNameReplaceSettings = ReaderNameReplaceSettings(),
    onNameReplaceChange: (ReaderNameReplaceSettings) -> Unit = {}
) {
    val tabPager = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()
    var draft by remember(settings) { mutableStateOf(settings) }
    var confirmReset by remember { mutableStateOf(false) }
    var showNameReplaceRules by remember { mutableStateOf(false) }
    LaunchedEffect(visible) {
        if (!visible) showNameReplaceRules = false
    }
    fun commit(value: ReaderSettings) {
        draft = value
        onSettingsChange(value)
    }

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = ReaderChromeMotion.bottomEnter,
        exit = ReaderChromeMotion.bottomExit
    ) {
        ReaderSheetSurface(
            visible = visible,
            onDismiss = onDismiss,
            modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()
                .height((LocalConfiguration.current.screenHeightDp * 0.5f).dp)
        ) { header ->
            Column {
                Row(
                    header.fillMaxWidth().padding(start = 16.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.reader_settings), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    TextButton(onClick = { confirmReset = true }) { Text(stringResource(R.string.reader_reset)) }
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, stringResource(R.string.close)) }
                }
                val reduced = LocalReduceMotion.current
                AppPageTabs(
                    labels = listOf(R.string.reader_tab_appearance, R.string.reader_tab_controls, R.string.reader_tab_toolbar)
                        .map { stringResource(it) },
                    selected = tabPager.currentPage,
                    modifier = Modifier.padding(horizontal = AppSpacing.lg),
                    position = { tabPager.currentPage + tabPager.currentPageOffsetFraction }
                ) { index ->
                    scope.launch {
                        if (reduced) tabPager.scrollToPage(index) else tabPager.animateScrollToPage(index)
                    }
                }
                HorizontalPager(state = tabPager, modifier = Modifier.weight(1f)) { tab ->
                    Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                            .padding(horizontal = AppSpacing.lg, vertical = AppSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(if (tab == 0) AppSpacing.md else 6.dp)
                    ) {
                    if (tab == 0) {
                        ReaderAppearanceSection(stringResource(R.string.reader_background)) {
                            Row(
                                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).selectableGroup(),
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val backgrounds = listOf(ReaderBackground.SYSTEM, ReaderBackground.CUSTOM_IMAGE) +
                                    ReaderBackground.entries.filterNot {
                                        it == ReaderBackground.SYSTEM || it == ReaderBackground.CUSTOM_IMAGE
                                    }
                                backgrounds.forEach { background ->
                                    ReaderBackgroundSwatch(
                                        background = background,
                                        selected = draft.background == background &&
                                            (background != ReaderBackground.SYSTEM || systemThemeSelected) &&
                                            (background != ReaderBackground.CUSTOM_IMAGE || customImageAvailable == true),
                                        enabled = background != ReaderBackground.CUSTOM_IMAGE || customImageAvailable != null,
                                        onClick = {
                                            when {
                                                background == ReaderBackground.CUSTOM_IMAGE && (customImageAvailable == false || draft.background == ReaderBackground.CUSTOM_IMAGE) ->
                                                    onConfigureImage()
                                                else -> {
                                                    if (background == ReaderBackground.SYSTEM) onFollowSystemTheme()
                                                    commit(draft.copy(background = background, useThemeBackgroundInDarkMode = false))
                                                }
                                            }
                                        },
                                        onLongClick = onConfigureImage.takeIf { background == ReaderBackground.CUSTOM_IMAGE }
                                    )
                                }
                            }
                        }
                        if (draft.background == ReaderBackground.CUSTOM_IMAGE) ReaderGlowQualityNotice()
                        ReaderAppearanceSection(stringResource(R.string.reader_font)) {
                            Row(
                                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
                            ) {
                                ReaderFont.entries.forEach { font ->
                                    ReaderAppearanceChip(
                                        selected = draft.font == font,
                                        onClick = { commit(draft.copy(font = font)) },
                                        label = {
                                            Text(
                                                stringResource(font.label()),
                                                fontFamily = if (draft.font == font) font.family() else FontFamily.Default
                                            )
                                        }
                                    )
                                }
                            }
                            if (!ReaderFontStore.isAvailable(draft.font)) {
                                Text(
                                    stringResource(R.string.reader_font_downloading),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        ReaderAppearanceSection(stringResource(R.string.reader_script)) {
                            ReaderSettingChoices(draft.script, listOf(
                                ReaderScript.ORIGINAL to stringResource(R.string.reader_script_original),
                                ReaderScript.SIMPLIFIED to stringResource(R.string.reader_script_simplified),
                                ReaderScript.TRADITIONAL to stringResource(R.string.reader_script_traditional)
                            ), tonal = true) { commit(draft.copy(script = it)) }
                        }
                        ReaderAppearanceSection(stringResource(R.string.reader_paging_method)) {
                            ReaderSettingChoices(draft.pageAnimation, listOf(
                                ReaderPageAnimation.VERTICAL_SCROLL to stringResource(R.string.reader_page_animation_vertical),
                                ReaderPageAnimation.HORIZONTAL_SLIDE to stringResource(R.string.reader_page_animation_slide),
                                ReaderPageAnimation.FADE to stringResource(R.string.reader_page_animation_fade),
                                ReaderPageAnimation.COVER to stringResource(R.string.reader_page_animation_cover)
                            ), tonal = true) { commit(draft.copy(pageAnimation = it)) }
                        }
                        ReaderLayoutSlider(draft, settings, ::commit) { draft = it }
                    } else if (tab == 1) {
                        val indentOptions = listOf(0, 2)
                        ChoiceSettingRow(
                            title = stringResource(R.string.reader_first_line_indent),
                            options = indentOptions.map { stringResource(R.string.reader_indent_chars, it) },
                            selectedIndex = indentOptions.indexOf(draft.firstLineIndentChars),
                            readerSheetStyle = true
                        ) { index ->
                            commit(draft.copy(firstLineIndentChars = indentOptions[index]))
                        }
                        ReaderToggle(stringResource(R.string.reader_show_system_status), draft.showSystemStatusBar) { commit(draft.copy(showSystemStatusBar = it)) }
                        ReaderToggle(stringResource(R.string.reader_show_system_navigation), draft.showSystemNavigationBar) { commit(draft.copy(showSystemNavigationBar = it)) }
                        ReaderToggle(stringResource(R.string.reader_show_chapter_name), draft.showChapterName) { commit(draft.copy(showChapterName = it)) }
                        ReaderToggle(stringResource(R.string.reader_show_time_battery), draft.showTimeBattery) { commit(draft.copy(showTimeBattery = it)) }
                        ReaderToggle(stringResource(R.string.reader_keep_screen_on), draft.keepScreenOn) { commit(draft.copy(keepScreenOn = it)) }
                        ReaderToggle(stringResource(R.string.settings_auto_resume_reading), draft.autoResumeLastReading) { commit(draft.copy(autoResumeLastReading = it)) }
                        HorizontalDivider(Modifier.padding(vertical = 8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(stringResource(R.string.reader_name_replace), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            TextButton(onClick = { showNameReplaceRules = true }) {
                                Text(stringResource(R.string.reader_name_replace_manage))
                            }
                            Switch(checked = nameReplaceSettings.enabled, onCheckedChange = {
                                onNameReplaceChange(nameReplaceSettings.copy(enabled = it))
                            })
                        }
                        HorizontalDivider(Modifier.padding(vertical = 8.dp))
                        ReaderToggle(stringResource(R.string.reader_long_press_underline), draft.longPressUnderline) { commit(draft.copy(longPressUnderline = it)) }
                        ReaderToggle(stringResource(R.string.reader_tap_paging), draft.tapPagingEnabled) { commit(draft.copy(tapPagingEnabled = it)) }
                        ReaderToggle(stringResource(R.string.reader_scroll_side_gestures), draft.scrollSideGesturesEnabled) { commit(draft.copy(scrollSideGesturesEnabled = it)) }
                        ReaderToggle(stringResource(R.string.reader_paged_bookmark_gestures), draft.pagedBookmarkGesturesEnabled) { commit(draft.copy(pagedBookmarkGesturesEnabled = it)) }
                        ReaderToggle(stringResource(R.string.reader_volume_paging), draft.volumeKeyPaging) { commit(draft.copy(volumeKeyPaging = it)) }
                        ReaderToggle(stringResource(R.string.reader_eye_protection), draft.eyeProtectionEnabled) { commit(draft.copy(eyeProtectionEnabled = it)) }
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                stringResource(R.string.reader_left_tap_action),
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1
                            )
                            Spacer(Modifier.weight(1f))
                            listOf(
                                false to stringResource(R.string.reader_left_tap_previous),
                                true to stringResource(R.string.reader_left_tap_next)
                            ).forEach { (value, label) ->
                                FilterChip(
                                    selected = draft.leftTapForward == value,
                                    onClick = { commit(draft.copy(leftTapForward = value)) },
                                    label = { Text(label, maxLines = 1) }
                                )
                            }
                        }
                    } else {
                        ReaderToolbarSettings(
                            tools = draft.toolbarTools,
                            order = draft.toolbarOrder,
                            onOrderChange = { order ->
                                commit(draft.copy(toolbarOrder = order, toolbarTools = order.filter { it in draft.toolbarTools }))
                            },
                            onChange = { commit(draft.copy(toolbarTools = it)) }
                        )
                    }
                    }
                }
            }
        }
    }

    if (showNameReplaceRules) {
        ReaderNameReplaceDialog(
            settings = nameReplaceSettings,
            onChange = onNameReplaceChange,
            onDismiss = { showNameReplaceRules = false }
        )
    }

    AppDialog(
        visible = confirmReset,
        onDismissRequest = { confirmReset = false },
        title = stringResource(R.string.reader_reset),
        message = stringResource(R.string.reader_reset_confirmation),
        confirmLabel = stringResource(R.string.reader_reset),
        dismissLabel = stringResource(R.string.cancel),
        destructive = true,
        onConfirm = {
            commit(ReaderSettings())
            confirmReset = false
        }
    )
}

@Composable
private fun ReaderAppearanceSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        Text(
            title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        content()
    }
}

@Composable
private fun ReaderAppearanceChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = label,
        shape = AppShapes.compact,
        border = null,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}

@Composable
private fun ReaderBackgroundSwatch(
    background: ReaderBackground,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null
) {
    val label = stringResource(background.label())
    val isSystem = background == ReaderBackground.SYSTEM
    val fill = if (isSystem) {
        if (isSystemInDarkTheme()) Color.Black else Color.White
    } else background.containerColor()
    val foreground = if (isSystem) {
        if (fill == Color.Black) Color.White else Color.Black
    } else background.contentColor()
    Box(
        modifier = Modifier.size(width = 60.dp, height = 72.dp)
            .clip(AppShapes.cover)
            .combinedClickable(enabled = enabled, role = Role.RadioButton, onClick = onClick, onLongClick = onLongClick)
            .semantics { this.selected = selected }
            .then(if (isSystem) Modifier else Modifier.semantics { contentDescription = label }),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Box(Modifier.size(58.dp, 70.dp).border(2.dp, MaterialTheme.colorScheme.primary, AppShapes.cover))
        }
        Box(
            modifier = Modifier.size(50.dp, 62.dp)
                .background(fill, AppShapes.cover)
                .border(1.dp, foreground.copy(alpha = .25f), AppShapes.cover),
            contentAlignment = Alignment.Center
        ) {
            if (isSystem) {
                Text(label, color = foreground, style = MaterialTheme.typography.labelSmall, maxLines = 1)
            } else if (background == ReaderBackground.CUSTOM_IMAGE) {
                Icon(Icons.Outlined.Image, contentDescription = null, tint = foreground, modifier = Modifier.size(20.dp))
            } else {
                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = foreground,
                    modifier = Modifier.size(22.dp))
            }
        }
    }
}

@Composable
private fun ReaderLayoutSlider(
    draft: ReaderSettings,
    settings: ReaderSettings,
    commit: (ReaderSettings) -> Unit,
    onDraftChange: (ReaderSettings) -> Unit
) {
    val labels = listOf(
        R.string.reader_font_size, R.string.reader_letter_spacing,
        R.string.reader_line_spacing, R.string.reader_paragraph_spacing,
        R.string.reader_page_spacing, R.string.reader_horizontal_padding
    )
    var index by androidx.compose.runtime.saveable.rememberSaveable { mutableIntStateOf(0) }
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)
    ) {
        labels.forEachIndexed { option, label ->
            ReaderAppearanceChip(
                selected = index == option,
                onClick = { index = option },
                label = { Text(stringResource(label), maxLines = 1) }
            )
        }
    }
    val value = when (index) {
        0 -> settings.fontSizeSp
        1 -> settings.letterSpacingSp
        2 -> settings.lineSpacingSp
        3 -> settings.paragraphSpacingDp
        4 -> settings.pageSpacingDp
        else -> settings.horizontalPaddingDp
    }
    val valueRange = when (index) {
        0 -> 14f..30f
        1 -> 0f..2f
        2 -> 4f..24f
        3 -> 0f..32f
        4 -> 16f..80f
        else -> 12f..48f
    }
    val steps = when (index) {
        0, 3, 4 -> 15
        1, 2 -> 19
        else -> 8
    }
    key(index) {
        ReaderSettingSlider(
            value = value,
            showStepButtons = true,
            valueLabel = {
                val amount = if (index == 1) "${(it * 10f).roundToInt() / 10f}" else "${it.roundToInt()}"
                amount + if (index >= 3) "dp" else "sp"
            },
            valueRange = valueRange,
            steps = steps,
            onValueChange = { changed ->
                onDraftChange(when (index) {
                    0 -> draft.copy(fontSizeSp = changed)
                    1 -> draft.copy(letterSpacingSp = changed)
                    2 -> draft.copy(lineSpacingSp = changed)
                    3 -> draft.copy(paragraphSpacingDp = changed)
                    4 -> draft.copy(pageSpacingDp = changed)
                    else -> draft.copy(horizontalPaddingDp = changed)
                })
            },
            onValueChangeFinished = { changed ->
                commit(when (index) {
                    0 -> draft.copy(fontSizeSp = changed)
                    1 -> draft.copy(letterSpacingSp = changed)
                    2 -> draft.copy(lineSpacingSp = changed)
                    3 -> draft.copy(paragraphSpacingDp = changed)
                    4 -> draft.copy(pageSpacingDp = changed)
                    else -> draft.copy(horizontalPaddingDp = changed)
                })
            }
        )
    }
}

@Composable
private fun ReaderToggle(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

private fun ReaderFont.label(): Int = when (this) {
    ReaderFont.SYSTEM -> R.string.reader_font_system
    ReaderFont.SERIF -> R.string.reader_font_serif
    ReaderFont.MONOSPACE -> R.string.reader_font_monospace
    ReaderFont.SANS_SERIF -> R.string.reader_font_sans_serif
    ReaderFont.CURSIVE -> R.string.reader_font_cursive
    ReaderFont.SOURCE_HAN_SERIF -> R.string.reader_font_source_serif
    ReaderFont.SOURCE_HAN_SANS -> R.string.reader_font_source_sans
    ReaderFont.LXGW_WENKAI -> R.string.reader_font_wenkai
}
private fun ReaderBackground.label(): Int = when (this) {
    ReaderBackground.SYSTEM -> R.string.reader_background_system
    ReaderBackground.PAPER -> R.string.reader_background_paper
    ReaderBackground.SEPIA -> R.string.reader_background_sepia
    ReaderBackground.DARK -> R.string.reader_background_dark
    ReaderBackground.MINT -> R.string.reader_background_mint
    ReaderBackground.LAVENDER -> R.string.reader_background_lavender
    ReaderBackground.SLATE -> R.string.reader_background_slate
    ReaderBackground.OLED -> R.string.reader_background_oled
    ReaderBackground.CUSTOM_IMAGE -> R.string.reader_background_image
}

@Composable
private fun <T> ReaderSettingChoices(
    selected: T,
    options: List<Pair<T, String>>,
    tonal: Boolean = false,
    onSelected: (T) -> Unit
) {
    FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        options.forEach { (value, label) ->
            if (tonal) {
                ReaderAppearanceChip(selected = selected == value, onClick = { onSelected(value) }, label = { Text(label) })
            } else {
                FilterChip(selected = selected == value, onClick = { onSelected(value) }, label = { Text(label) })
            }
        }
    }
}

@Composable
private fun ReaderSettingSlider(
    value: Float,
    valueLabel: (Float) -> String,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: (Float) -> Unit,
    showStepButtons: Boolean = false
) {
    var sliderPosition by remember(value) { mutableFloatStateOf(value) }
    val interactionSource = remember { MutableInteractionSource() }
    val committedValue by rememberUpdatedState(value)
    val currentOnChange by rememberUpdatedState(onValueChange)
    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            if (interaction is DragInteraction.Cancel) {
                sliderPosition = committedValue
                currentOnChange(committedValue)
            }
        }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showStepButtons) {
                IconButton(enabled = sliderPosition > valueRange.start, onClick = {
                    sliderPosition = (sliderPosition - (valueRange.endInclusive - valueRange.start) / (steps + 1)).coerceIn(valueRange)
                    onValueChange(sliderPosition)
                    onValueChangeFinished(sliderPosition)
                }) { Icon(Icons.Default.Remove, stringResource(R.string.reader_setting_decrease)) }
            }
            Slider(
                value = sliderPosition,
                interactionSource = interactionSource,
                onValueChange = { sliderPosition = it; onValueChange(it) },
                onValueChangeFinished = { onValueChangeFinished(sliderPosition) },
                valueRange = valueRange,
                steps = steps,
                modifier = Modifier.weight(1f).height(40.dp)
            )
            if (showStepButtons) {
                IconButton(enabled = sliderPosition < valueRange.endInclusive, onClick = {
                    sliderPosition = (sliderPosition + (valueRange.endInclusive - valueRange.start) / (steps + 1)).coerceIn(valueRange)
                    onValueChange(sliderPosition)
                    onValueChangeFinished(sliderPosition)
                }) { Icon(Icons.Default.Add, stringResource(R.string.reader_setting_increase)) }
            }
        }
        Surface(shape = AppShapes.pill, color = MaterialTheme.colorScheme.secondaryContainer) {
            Text(
                valueLabel(sliderPosition),
                modifier = Modifier.padding(horizontal = AppSpacing.md, vertical = AppSpacing.xs),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}
