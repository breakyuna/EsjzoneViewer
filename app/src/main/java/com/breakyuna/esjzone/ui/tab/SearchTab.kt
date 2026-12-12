@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.breakyuna.esjzone.ui.tab

import com.breakyuna.esjzone.ui.designsystem.wideContentWidth
import com.breakyuna.esjzone.ui.designsystem.AppRefreshBox
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import com.breakyuna.esjzone.ui.designsystem.GlobalText as Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.breakyuna.esjzone.ui.designsystem.globalStringResource as stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.breakyuna.esjzone.R
import com.breakyuna.esjzone.database.entity.SearchHistory
import com.breakyuna.esjzone.network.LocalAuthorization
import com.breakyuna.esjzone.ui.designsystem.AppShapes
import com.breakyuna.esjzone.ui.designsystem.AppSpacing
import androidx.compose.material3.Scaffold
import com.breakyuna.esjzone.ui.discovery.DiscoveryEmptyState
import com.breakyuna.esjzone.ui.discovery.DiscoveryLoadingState
import com.breakyuna.esjzone.ui.discovery.DiscoverySearchTopBar
import com.breakyuna.esjzone.ui.discovery.buildSearchTagExpression
import com.breakyuna.esjzone.ui.discovery.normalizeSearchLineBreaks
import com.breakyuna.esjzone.ui.navigation.AppNavigator
import com.breakyuna.esjzone.ui.navigation.AppTab
import com.breakyuna.esjzone.ui.navigation.AppTabOptions
import com.breakyuna.esjzone.ui.navigation.rememberAppViewModel
import com.breakyuna.esjzone.ui.page.DiscoverySearchResults
import com.breakyuna.esjzone.ui.page.SearchPageModel
import com.breakyuna.esjzone.util.formattedDate

object SearchTab : AppTab {
    override val key: String = "SearchTab"
    private fun readResolve(): Any = SearchTab

    override val options: AppTabOptions
        @Composable
        get() = AppTabOptions(
            index = 5,
            title = stringResource(R.string.screen_main_tab_search),
            icon = androidx.compose.ui.graphics.vector.rememberVectorPainter(image = Icons.Filled.Search)
        )

    @Composable
    override fun Content(navigator: AppNavigator) {
        val authorization = LocalAuthorization.current
        val searchModel = rememberAppViewModel { SearchPageModel(authorization) }
        val searchState by searchModel.state.collectAsStateWithLifecycle()
        val historyModel = rememberAppViewModel { SearchHistoryModel() }
        val historyState by historyModel.state.collectAsStateWithLifecycle()
        var query by rememberSaveable { mutableStateOf("") }
        var excluded by rememberSaveable { mutableStateOf("") }
        var tagRowExpanded by rememberSaveable { mutableStateOf(false) }
        var activeKeyword by rememberSaveable { mutableStateOf<String?>(null) }
        var category by rememberSaveable { mutableIntStateOf(0) }
        var sort by rememberSaveable { mutableIntStateOf(1) }

        fun submit(value: String, exclusion: String = excluded) {
            val expression = buildSearchTagExpression(value, exclusion)
            if (!expression.canSearch) return
            query = normalizeSearchLineBreaks(value).trim()
            if (exclusion.isEmpty()) excluded = ""
            val keyword = expression.query
            if (activeKeyword == keyword) {
                searchModel.search(keyword, category, sort)
            } else {
                activeKeyword = keyword
            }
            historyModel.save(keyword)
        }

        Scaffold(
            topBar = {
                DiscoverySearchTopBar(
                    query = query,
                    onQueryChange = { query = it },
                    excluded = excluded,
                    onExcludedChange = { excluded = it },
                    tagRowExpanded = tagRowExpanded,
                    onTagRowExpandedChange = { tagRowExpanded = it },
                    onSearch = { submit(query) },
                    onClear = {
                        query = ""
                        activeKeyword = null
                    },
                    onBack = { navigator.pop() }
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { padding ->
            AppRefreshBox(
                enabled = !activeKeyword.isNullOrBlank(),
                isRefreshing = searchModel.isRefreshing,
                onRefresh = {
                    activeKeyword?.let { searchModel.refresh(it, category, sort) }
                },
                modifier = Modifier.fillMaxSize().padding(padding)
            ) {
                activeKeyword?.let { current ->
                    DiscoverySearchResults(
                        model = searchModel,
                        state = searchState,
                        keyword = current,
                        category = category,
                        sort = sort,
                        onCategoryChange = { category = it },
                        onSortChange = { sort = it },
                        onRetry = {
                            searchModel.search(current, category, sort, forceRefresh = true)
                        },
                        navigator = navigator,
                        modifier = Modifier.fillMaxSize()
                    )
                } ?: SearchHistoryList(
                    state = historyState,
                    onClear = historyModel::clear,
                    onSelect = { submit(it, exclusion = "") },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        LaunchedEffect(Unit) { historyModel.load() }
        LaunchedEffect(activeKeyword, category, sort) {
            activeKeyword?.let { searchModel.search(it, category, sort) }
        }
    }
}

@Composable
internal fun SearchHistoryList(
    state: SearchHistoryModel.State,
    onClear: () -> Unit,
    onSelect: (String) -> Unit,
    modifier: Modifier
) {
    if (state.loading) {
        DiscoveryLoadingState(modifier = modifier)
        return
    }
    val historyBatches = remember(state.histories) {
        state.histories.sortedByDescending { it.time }.chunked(12)
    }
    LazyColumn(
        modifier = modifier.wideContentWidth(),
        contentPadding = PaddingValues(horizontal = AppSpacing.lg, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
    ) {
        item(key = "history-heading", contentType = "heading") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.History, contentDescription = null)
                Text(
                    text = stringResource(R.string.search_local_history),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f).padding(start = AppSpacing.sm)
                )
                if (state.histories.isNotEmpty()) {
                    TextButton(onClick = onClear) {
                        Icon(Icons.Filled.DeleteSweep, contentDescription = null)
                        Text(stringResource(R.string.search_clear_history))
                    }
                }
            }
        }
        if (state.histories.isEmpty()) {
            item(key = "history-empty", contentType = "empty") {
                DiscoveryEmptyState(
                    title = stringResource(R.string.search_no_history),
                    message = stringResource(R.string.search_no_results_message)
                )
            }
        } else {
            items(historyBatches, key = { "history-chips:${it.first().index}" }, contentType = { "chips" }) { histories ->
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
                ) {
                    histories.forEach { history ->
                        key("history:${history.index}") {
                            SearchHistoryChip(
                                keyword = history.keyword,
                                onSelect = { onSelect(history.keyword) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchHistoryChip(
    keyword: String,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    SuggestionChip(
        onClick = onSelect,
        label = {
            Text(
                text = keyword,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        shape = AppShapes.pill,
        colors = SuggestionChipDefaults.suggestionChipColors(
            containerColor = MaterialTheme.colorScheme.surface,
            labelColor = MaterialTheme.colorScheme.primary
        ),
        border = null,
        modifier = modifier.semantics {
            contentDescription = keyword
        }
    )
}
