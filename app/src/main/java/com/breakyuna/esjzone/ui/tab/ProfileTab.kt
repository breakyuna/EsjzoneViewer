@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.breakyuna.esjzone.ui.tab

import com.breakyuna.esjzone.ui.designsystem.inkLandscape
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.text.style.TextAlign
import com.breakyuna.esjzone.ui.component.AppSectionTitle
import com.breakyuna.esjzone.ui.designsystem.AppStateContent
import com.breakyuna.esjzone.ui.designsystem.appUsesWideLayout
import com.breakyuna.esjzone.ui.component.SelectableProse
import com.breakyuna.esjzone.ui.designsystem.AppRefreshBox
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TextButton
import com.breakyuna.esjzone.ui.designsystem.GlobalText as Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import com.breakyuna.esjzone.ui.designsystem.globalStringResource as stringResource
import androidx.compose.ui.unit.dp
import com.breakyuna.esjzone.R
import com.breakyuna.esjzone.app.PresentationAccess
import com.breakyuna.esjzone.app.cacheUserProfile
import com.breakyuna.esjzone.app.profileCachePrefix
import com.breakyuna.esjzone.novellibrary.user.UserProfile
import com.breakyuna.esjzone.network.EsjzoneUrls
import com.breakyuna.esjzone.network.LocalAuthorization
import com.breakyuna.esjzone.ui.navigation.AppNavigator
import com.breakyuna.esjzone.ui.navigation.LocalFloatingNavPadding
import com.breakyuna.esjzone.network.features.getUserProfile
import com.breakyuna.esjzone.ui.designsystem.AccountIconBadge
import com.breakyuna.esjzone.ui.designsystem.accountContentWidth
import com.breakyuna.esjzone.ui.designsystem.AppProfileAvatarImage
import com.breakyuna.esjzone.ui.designsystem.AppShapes
import com.breakyuna.esjzone.ui.designsystem.AppShimmerPlaceholder
import com.breakyuna.esjzone.ui.designsystem.AppSpacing
import com.breakyuna.esjzone.ui.designsystem.AppTypography
import com.breakyuna.esjzone.ui.navigation.AppTab
import com.breakyuna.esjzone.ui.navigation.AppTabOptions
import com.breakyuna.esjzone.ui.page.BookmarksPage
import com.breakyuna.esjzone.ui.page.DownloadPage
import com.breakyuna.esjzone.ui.page.SettingsPage
import com.breakyuna.esjzone.ui.navigation.ContainerTransformTarget
import com.breakyuna.esjzone.ui.navigation.containerTransformContent
import com.breakyuna.esjzone.ui.navigation.containerTransformSource
import com.breakyuna.esjzone.ui.page.ReadingStatisticsPage
import com.breakyuna.esjzone.ui.page.ExperienceRecordsPage
import com.breakyuna.esjzone.ui.page.SystemMessagesPage
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Notifications
import com.breakyuna.esjzone.util.AppLogger
import com.breakyuna.esjzone.util.LocaleHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import androidx.compose.ui.graphics.vector.rememberVectorPainter

/** Account hub. Cached profile data makes this tab useful while offline. */
object ProfileTab : AppTab {
    private fun readResolve(): Any = ProfileTab

    override val options: AppTabOptions
        @Composable get() = AppTabOptions(3, stringResource(R.string.screen_main_tab_profile), rememberVectorPainter(image = Icons.Filled.Person))

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(navigator: AppNavigator) {
        val authorization = LocalAuthorization.current
        val domain = authorization.domain.ifBlank { PresentationAccess.settings.domain.value }
        val loginSessionChanges by PresentationAccess.client.loginSessionChanges.collectAsStateWithLifecycle()
        val loginSessionRevision = loginSessionChanges[domain] ?: 0L
        val avatarCacheKey = remember(domain, authorization) {
            "${profileCachePrefix(authorization, domain)}avatar"
        }
        var profileName by rememberSaveable(domain, authorization.ewsKey) { mutableStateOf<String?>(null) }
        var profileAvatar by rememberSaveable(domain, authorization.ewsKey) { mutableStateOf("") }
        var profileExp by rememberSaveable(domain, authorization.ewsKey) { mutableStateOf<Int?>(null) }
        var profileLevel by rememberSaveable(domain, authorization.ewsKey) { mutableStateOf<String?>(null) }
        var loading by remember(domain, authorization) { mutableStateOf(true) }
        var retry by remember { mutableStateOf(0) }
        val profile = profileName?.let {
            UserProfile(it, profileAvatar, profileExp, profileLevel)
        }
        val menuItems = profileMenuItems()
        val wide = appUsesWideLayout()

        LaunchedEffect(domain, authorization.ewsKey, authorization.ewsToken) {
            val prefix = profileCachePrefix(authorization, domain)
            // Comment confirmation persists the exact profile used as evidence.
            // Observe it so a retained tab updates without another network request.
            PresentationAccess.database.cacheDao().observeByKey("${prefix}experience")
                .map { it?.value?.toIntOrNull() }
                .distinctUntilChanged()
                .collect { profileExp = it }
        }

        LaunchedEffect(domain, authorization.ewsKey, authorization.ewsToken, retry, loginSessionRevision) {
            loading = true
            val prefix = profileCachePrefix(authorization, domain)
            try {
                val cached = withContext(Dispatchers.IO) {
                    val dao = PresentationAccess.database.cacheDao()
                    val name = dao.findByKey("${prefix}name")?.value
                    val avatar = dao.findByKey("${prefix}avatar")?.value.orEmpty()
                    val experience = dao.findByKey("${prefix}experience")?.value?.toIntOrNull()
                    val level = dao.findByKey("${prefix}level")?.value?.takeIf(String::isNotBlank)
                    name?.takeIf(String::isNotBlank)?.let {
                        UserProfile(it, avatar, experience, level)
                    }
                }
                if (cached != null) {
                    profileName = cached.name
                    profileAvatar = cached.avatarUrl
                    profileLevel = cached.level
                }
            } catch (e: CancellationException) { throw e } catch (e: Exception) { AppLogger.w("ProfileTab", "Failed to read cached profile", e) }
            try {
                val fresh = withContext(Dispatchers.IO) {
                    PresentationAccess.client.getUserProfile(
                        authorization,
                        forceRefresh = retry > 0
                    )
                }
                profileName = fresh.name
                profileAvatar = fresh.avatarUrl
                profileLevel = fresh.level?.trim()?.takeIf(String::isNotBlank)
                withContext(Dispatchers.IO) { cacheUserProfile(authorization, domain, fresh) }
            } catch (e: CancellationException) { throw e } catch (e: Exception) { AppLogger.w("ProfileTab", "Profile unavailable; using local snapshot", e) } finally { loading = false }
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.navigation_profile), style = AppTypography.headlineSmall) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            }
        ) { padding ->
            val navPadding = LocalFloatingNavPadding.current
            val layoutDirection = LocalLayoutDirection.current
            AppRefreshBox(
                isRefreshing = loading,
                onRefresh = { if (!loading) retry++ },
                modifier = Modifier.fillMaxSize().padding(top = padding.calculateTopPadding())
            ) {
            LazyColumn(
                Modifier
                    .fillMaxSize()
                    .accountContentWidth(),
                contentPadding = PaddingValues(
                    start = AppSpacing.lg + navPadding.calculateStartPadding(layoutDirection),
                    end = AppSpacing.lg,
                    top = AppSpacing.lg,
                    bottom = AppSpacing.lg + navPadding.calculateBottomPadding()
                ),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
            ) {
                if (wide) {
                    item(key = "profile-wide-hub") {
                        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xl)) {
                            Box(Modifier.weight(1f)) {
                                ProfileHero(profile, domain, avatarCacheKey, loading, onRetry = { retry++ })
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                                AppSectionTitle(stringResource(R.string.profile_tools))
                                ProfileActions(menuItems) { navigator.pushIfNotCurrent(it.destination) }
                            }
                        }
                    }
                } else {
                    item(key = "profile-hero") { ProfileHero(profile, domain, avatarCacheKey, loading, onRetry = { retry++ }) }
                    item(key = "profile-menu-title") {
                        AppSectionTitle(stringResource(R.string.profile_tools))
                    }
                    item(key = "profile-actions") {
                        ProfileActions(menuItems) { navigator.pushIfNotCurrent(it.destination) }
                    }
                }
            }
            }
        }
    }
}

private data class ProfileMenuItem(val target: ContainerTransformTarget, val icon: ImageVector, val title: String, val destination: com.breakyuna.esjzone.ui.navigation.AppDestination)

@Composable
private fun profileMenuItems(): List<ProfileMenuItem> = listOf(
    ProfileMenuItem(ContainerTransformTarget.READING_STATISTICS, Icons.Filled.QueryStats, stringResource(R.string.reading_stats_title), ReadingStatisticsPage),
    ProfileMenuItem(ContainerTransformTarget.BOOKMARKS, Icons.Filled.Bookmark, stringResource(R.string.bookmarks), BookmarksPage),
    ProfileMenuItem(ContainerTransformTarget.DOWNLOADS, Icons.Filled.Download, stringResource(R.string.downloads), DownloadPage),
    ProfileMenuItem(ContainerTransformTarget.SYSTEM_MESSAGES, Icons.Filled.Notifications, stringResource(R.string.member_messages), SystemMessagesPage),
    ProfileMenuItem(ContainerTransformTarget.EXPERIENCE_RECORDS, Icons.Filled.MilitaryTech, stringResource(R.string.member_experience_records), ExperienceRecordsPage),
    ProfileMenuItem(ContainerTransformTarget.SETTINGS, Icons.Filled.Settings, stringResource(R.string.settings), SettingsPage)
)

@Composable
private fun ProfileActions(items: List<ProfileMenuItem>, onClick: (ProfileMenuItem) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
        items.chunked(2).forEach { pair ->
            Row(
                Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)
            ) {
                pair.forEach { item ->
                    ProfileAction(item, Modifier.weight(1f).fillMaxHeight()) { onClick(item) }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ProfileHero(profile: UserProfile?, domain: String, avatarCacheKey: String, loading: Boolean, onRetry: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth().clip(AppShapes.prominent).background(colors.surface)
            .inkLandscape().padding(AppSpacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
    ) {
        AppStateContent(
            profile to loading,
            contentKey = { (value, busy) ->
                if (value != null) "result" else if (busy) "loading" else "empty"
            }
        ) { (user, busy) ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
            ) {
                if (user == null && busy) {
                    AppShimmerPlaceholder(Modifier.size(80.dp), shape = CircleShape)
                    AppShimmerPlaceholder(Modifier.fillMaxWidth(.45f).height(24.dp))
                } else if (user == null) {
                    AccountIconBadge(Icons.Filled.Person)
                    Text(stringResource(R.string.navigation_profile), style = AppTypography.titleLarge)
                    TextButton(onClick = onRetry) { Text(stringResource(R.string.retry)) }
                } else {
                    AppProfileAvatarImage(
                        model = EsjzoneUrls.resolve(user.avatarUrl, EsjzoneUrls.baseForDomain(domain)),
                        cacheKey = avatarCacheKey,
                        contentDescription = user.name,
                        modifier = Modifier.size(80.dp).border(2.dp, colors.primary, CircleShape)
                            .padding(5.dp).clip(CircleShape)
                    )
                    SelectableProse {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)
                        ) {
                            Text(user.name, style = AppTypography.headlineSmall, color = colors.onSurface,
                                textAlign = TextAlign.Center)
                            val experience = user.exp?.let { stringResource(R.string.profile_experience, it) }
                            val details = listOfNotNull(
                                user.level?.trim()?.takeIf(String::isNotBlank),
                                experience
                            ).joinToString("  ·  ")
                            if (details.isNotBlank()) {
                                Text(details, style = AppTypography.labelLarge, color = colors.primary,
                                    textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
        }
        Text(domain, style = AppTypography.bodySmall, color = colors.onSurfaceVariant)
    }
}

@Composable
private fun ProfileAction(item: ProfileMenuItem, modifier: Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val accent = when (item.target) {
        ContainerTransformTarget.READING_STATISTICS, ContainerTransformTarget.EXPERIENCE_RECORDS -> colors.tertiary
        ContainerTransformTarget.BOOKMARKS, ContainerTransformTarget.SYSTEM_MESSAGES -> colors.primary
        else -> colors.secondary
    }
    Surface(
        onClick = onClick,
        modifier = modifier.containerTransformSource(item.target),
        shape = AppShapes.standard,
        color = colors.surface
    ) {
        Column(
            Modifier.containerTransformContent().fillMaxWidth().padding(AppSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                Icon(item.icon, null, tint = accent, modifier = Modifier.size(36.dp)
                    .background(accent.copy(alpha = .1f), AppShapes.compact).padding(7.dp))
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null,
                    tint = colors.outline, modifier = Modifier.size(18.dp))
            }
            Text(item.title, style = AppTypography.titleSmall)
        }
    }
}
