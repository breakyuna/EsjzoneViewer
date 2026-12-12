package com.breakyuna.esjzone.ui.screen
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.breakyuna.esjzone.ui.designsystem.InkBookMark
import androidx.compose.foundation.layout.fillMaxWidth
import com.breakyuna.esjzone.ui.designsystem.inkLandscape
import com.breakyuna.esjzone.app.PresentationAccess

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import com.breakyuna.esjzone.ui.designsystem.GlobalText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.breakyuna.esjzone.ui.designsystem.globalStringResource as stringResource
import androidx.compose.ui.unit.dp
import com.breakyuna.esjzone.ui.navigation.AppNavKey
import com.breakyuna.esjzone.ui.navigation.AppNavigator
import com.breakyuna.esjzone.ui.navigation.AppDestination
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.breakyuna.esjzone.database.BookshelfRepository
import com.breakyuna.esjzone.network.Authorization
import com.breakyuna.esjzone.network.hasCredentials
import com.breakyuna.esjzone.util.AppLogger
import com.breakyuna.esjzone.R
import com.breakyuna.esjzone.ui.designsystem.AppTypography

class LoadingScreen : AppDestination {

    override val key: String = "LoadingScreen"

    override val navKey = AppNavKey.Loading

    @Composable
    override fun Content(navigator: AppNavigator) {

        SessionLoadingContent()

        LaunchedEffect(Unit) {
            AppLogger.i("Startup", "Restoring local login state")
            val authorization = withContext(Dispatchers.IO) {
                try {
                    val dao = PresentationAccess.database.cacheDao()
                    val ewsKey = dao.findByKey("ews_key")?.value ?: "null"
                    val ewsToken = dao.findByKey("ews_token")?.value ?: "null"
                    val sessionDomain = dao.findByKey("session_domain")?.value
                    val selectedDomain = PresentationAccess.settings.domain.value
                    val legacyAuthorization = Authorization(ewsKey, ewsToken, selectedDomain)
                    val legacySession = legacyAuthorization.takeIf {
                        it.hasCredentials() &&
                            (sessionDomain.isNullOrBlank() || sessionDomain == selectedDomain)
                    }
                    val storedAuthorization = PresentationAccess.client.restoreAuthorization(
                        selectedDomain,
                        legacySession
                    )
                    // Older releases kept the session in the Room cache table. Once the
                    // secure cookie jar has imported it, remove the legacy rows so they
                    // cannot remain in local backups or be read by unrelated code.
                    if (storedAuthorization != null || !legacyAuthorization.hasCredentials()) {
                        dao.deleteByKey("ews_key")
                        dao.deleteByKey("ews_token")
                        dao.deleteByKey("session_domain")
                    }
                    storedAuthorization?.takeIf { it.hasCredentials() }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    AppLogger.e("LoadingScreen", "Failed to restore local state", e)
                    null
                }
            }

            AppLogger.i("Startup", "Local login state restored; preparing storage setup")
            PresentationAccess.storage.prepareSetup(restoredSession = authorization != null)
            AppLogger.i("Startup", "Storage setup ready; opening destination")
            if (authorization != null) {
                // Start the shelf retry/import in the process-scoped worker.
                // MainScreen and the shelf itself remain local-first and do
                // not wait for this network operation.
                if (PresentationAccess.client.hasSiteSession(authorization.domain)) {
                    BookshelfRepository.scheduleSync(authorization, delayMillis = 1000L)
                }
                navigator.replace(MainScreen(authorization = authorization))
            } else {
                navigator.replace(LoginScreen)
            }
        }
    }

}

/** Shared loading presentation; only LoadingScreen owns session import and navigation. */
@Composable
internal fun SessionLoadingContent(animateLogo: Boolean = false, onRetry: (() -> Unit)? = null) {
    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).inkLandscape().safeDrawingPadding().testTag("session-loading"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.verticalScroll(rememberScrollState()).padding(32.dp)
        ) {
            InkBookMark(Modifier.size(92.dp), animate = animateLogo)
            Text(stringResource(R.string.app_name), style = AppTypography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground)
            if (onRetry == null) {
                LinearProgressIndicator(Modifier.fillMaxWidth(.42f))
            } else {
                Text(stringResource(R.string.startup_failed), style = AppTypography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = onRetry) { Text(stringResource(R.string.retry)) }
            }
        }
    }
}
