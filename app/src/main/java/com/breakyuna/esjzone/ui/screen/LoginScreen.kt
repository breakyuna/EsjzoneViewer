package com.breakyuna.esjzone.ui.screen
import com.breakyuna.esjzone.ui.designsystem.InkBookMark
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Row
import com.breakyuna.esjzone.ui.designsystem.inkLandscape
import com.breakyuna.esjzone.ui.designsystem.AppStateContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import com.breakyuna.esjzone.ui.designsystem.LocalReduceMotion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.breakyuna.esjzone.ui.designsystem.AppMotion
import com.breakyuna.esjzone.app.PresentationAccess
import com.breakyuna.esjzone.network.LoadFailureKind
import com.breakyuna.esjzone.network.loadFailureKind

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import com.breakyuna.esjzone.ui.designsystem.GlobalText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.breakyuna.esjzone.ui.designsystem.globalStringResource as stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.breakyuna.esjzone.ui.navigation.AppNavKey
import com.breakyuna.esjzone.ui.navigation.AppNavigator
import com.breakyuna.esjzone.ui.navigation.AppDestination
import com.breakyuna.esjzone.R
import com.breakyuna.esjzone.database.BookshelfRepository
import com.breakyuna.esjzone.network.features.loginMirrors
import kotlinx.coroutines.flow.first
import com.breakyuna.esjzone.ui.component.AppGroup
import com.breakyuna.esjzone.ui.component.AppSectionHeader
import com.breakyuna.esjzone.ui.designsystem.AppShapes
import com.breakyuna.esjzone.ui.designsystem.AppTypography
import com.breakyuna.esjzone.util.AppLogger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

import com.breakyuna.esjzone.ui.navigation.AppExitBackHandler

object LoginScreen : AppDestination {
    private fun readResolve(): Any = LoginScreen

    override val navKey = AppNavKey.Login

    @Composable
    override fun Content(navigator: AppNavigator) {
        AppExitBackHandler()
        val scope = rememberCoroutineScope()
        val currentDomain by PresentationAccess.settings.domain
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var passwordVisible by remember { mutableStateOf(false) }
        var emailError by remember { mutableStateOf(false) }
        var passwordError by remember { mutableStateOf(false) }
        var loggingIn by remember { mutableStateOf(false) }
        var loginFailed by remember { mutableStateOf(false) }
        var loginNetworkFailed by remember { mutableStateOf(false) }
        var accountMismatch by remember { mutableStateOf(false) }

        fun submit() {
            emailError = email.trim().isBlank()
            passwordError = password.isBlank()
            accountMismatch = PresentationAccess.client.matchesActiveAccountEmail(email) == false
            if (emailError || passwordError || accountMismatch || loggingIn) return
            loggingIn = true
            loginFailed = false
            loginNetworkFailed = false
            val selectedDomain = currentDomain
            scope.launch {
                try {
                    val authorization = PresentationAccess.client.loginMirrors(email.trim(), password, selectedDomain)
                    if (authorization != null) {
                        if (authorization.domain != selectedDomain) {
                            PresentationAccess.settings.setDomain(authorization.domain)
                            PresentationAccess.settings.domainFlow.first { it == authorization.domain }
                        }
                        password = ""
                        BookshelfRepository.scheduleSync(authorization, delayMillis = 2000L)
                        navigator.replace(MainScreen(authorization))
                    } else {
                        loginFailed = true
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    AppLogger.e("LoginScreen", "Login flow failed", e)
                    loginNetworkFailed = e.loadFailureKind() == LoadFailureKind.NETWORK
                    loginFailed = !loginNetworkFailed
                } finally {
                    loggingIn = false
                }
            }
        }

        Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                .inkLandscape()
                .safeDrawingPadding()
                .imePadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    InkBookMark(Modifier.size(56.dp))
                    Text(stringResource(R.string.app_name), style = AppTypography.displayLarge,
                        color = MaterialTheme.colorScheme.primary)
                }

                AppGroup {
                    AppSectionHeader(
                        title = stringResource(R.string.login_account_title),
                        modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
                    )
                    OutlinedTextField(
                        shape = AppShapes.standard,
                        value = email,
                        onValueChange = { email = it; emailError = false; accountMismatch = false; loginFailed = false; loginNetworkFailed = false },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        enabled = !loggingIn,
                        singleLine = true,
                        isError = emailError,
                        label = { Text(stringResource(R.string.email)) },
                        supportingText = if (emailError) {
                            { Text(stringResource(R.string.field_required)) }
                        } else null,
                        leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        )
                    )
                    OutlinedTextField(
                        shape = AppShapes.standard,
                        value = password,
                        onValueChange = { password = it; passwordError = false; loginFailed = false; loginNetworkFailed = false },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        enabled = !loggingIn,
                        singleLine = true,
                        isError = passwordError,
                        label = { Text(stringResource(R.string.password)) },
                        supportingText = if (passwordError) {
                            { Text(stringResource(R.string.field_required)) }
                        } else null,
                        leadingIcon = { Icon(Icons.Filled.Key, contentDescription = null) },
                        trailingIcon = {
                            IconButton(
                                onClick = { passwordVisible = !passwordVisible },
                                enabled = !loggingIn
                            ) {
                                Icon(
                                    if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                    contentDescription = stringResource(
                                        if (passwordVisible) R.string.password_hide else R.string.password_show
                                    )
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { submit() })
                    )
                    val reducedMotion = LocalReduceMotion.current
                    AnimatedVisibility(visible = accountMismatch,
                        enter = if (reducedMotion) EnterTransition.None
                            else expandVertically(AppMotion.spatialDefault()) + fadeIn(tween(AppMotion.quick)),
                        exit = if (reducedMotion) ExitTransition.None
                            else shrinkVertically(AppMotion.spatialFast()) + fadeOut(tween(AppMotion.quick))
                    ) {
                        Text(
                            text = stringResource(R.string.login_same_account_required),
                            style = AppTypography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                .semantics { liveRegion = LiveRegionMode.Polite }
                        )
                    }
                    AnimatedVisibility(visible = loginFailed || loginNetworkFailed,
                        enter = if (reducedMotion) EnterTransition.None
                            else expandVertically(AppMotion.spatialDefault()) + fadeIn(tween(AppMotion.quick)),
                        exit = if (reducedMotion) ExitTransition.None
                            else shrinkVertically(AppMotion.spatialFast()) + fadeOut(tween(AppMotion.quick))
                    ) {
                        Text(
                            text = stringResource(if (loginNetworkFailed) R.string.login_network_fail else R.string.login_fail),
                            style = AppTypography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                .semantics { liveRegion = LiveRegionMode.Polite }
                        )
                    }
                    Button(
                        onClick = ::submit,
                        enabled = !loggingIn,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp).heightIn(min = 54.dp),
                        shape = AppShapes.pill
                    ) {
                        AppStateContent(loggingIn, contentKey = { it }) { busy ->
                            if (busy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Text(stringResource(R.string.button_login))
                            }
                        }
                    }
                }
            }
        }
    }
}
