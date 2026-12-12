package com.breakyuna.esjzone

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.breakyuna.esjzone.ui.designsystem.AppDialog
import com.breakyuna.esjzone.ui.designsystem.AppRefreshBox
import com.breakyuna.esjzone.ui.designsystem.LocalReduceMotion
import com.breakyuna.esjzone.ui.discovery.DiscoveryFilterMenu
import com.breakyuna.esjzone.ui.discovery.DiscoveryFilterOption
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppInteractionInstrumentedTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun deletionDisablesCancelWhileBusyAndAllowsRetryAfterFailure() {
        val busy = mutableStateOf(false)
        val visible = mutableStateOf(true)
        val error = mutableStateOf<String?>(null)
        var attempts = 0
        compose.setContent {
            CompositionLocalProvider(LocalReduceMotion provides true) {
                AppDialog(
                    visible = visible.value,
                    onDismissRequest = { visible.value = false },
                    title = "Remove selection",
                    message = "Confirm removal",
                    confirmLabel = "Delete",
                    dismissLabel = "Cancel",
                    destructive = true,
                    busy = busy.value,
                    error = error.value,
                    onConfirm = {
                        attempts++
                        if (attempts == 1) busy.value = true else visible.value = false
                    }
                )
            }
        }
        compose.onNodeWithText("Delete").performClick()
        compose.onNodeWithText("Delete").assertIsNotEnabled()
        compose.onNodeWithText("Cancel").assertIsNotEnabled()
        compose.runOnIdle {
            busy.value = false
            error.value = "Retry removal"
        }
        compose.onNodeWithText("Retry removal").assertIsDisplayed()
        compose.onNodeWithText("Delete").performClick()
        compose.onNodeWithText("Remove selection").assertDoesNotExist()
        compose.runOnIdle { assertEquals(2, attempts) }
    }

    @Test
    fun choosingCurrentFilterDoesNotReloadResults() {
        val options = listOf(DiscoveryFilterOption(1, "Newest"), DiscoveryFilterOption(2, "Popular"))
        val selected = mutableStateOf(options.first())
        val changes = mutableListOf<Int>()
        compose.setContent {
            DiscoveryFilterMenu(
                label = "Sort", selected = selected.value, options = options,
                onSelected = { value ->
                    changes.add(value)
                    selected.value = options.single { it.value == value }
                }
            )
        }
        compose.onNodeWithText("Sort").performClick()
        compose.onNode(hasText("Newest") and isSelected()).performClick()
        compose.runOnIdle { assertEquals(emptyList<Int>(), changes) }
        compose.onNodeWithText("Sort").performClick()
        compose.onNodeWithText("Popular").performClick()
        compose.runOnIdle { assertEquals(listOf(2), changes) }
    }

    @Test
    fun disabledPullCannotRefreshAndActiveRefreshCannotBeQueuedTwice() {
        val enabled = mutableStateOf(false)
        val refreshing = mutableStateOf(false)
        var requests = 0
        compose.setContent {
            CompositionLocalProvider(LocalReduceMotion provides true) {
                AppRefreshBox(
                    isRefreshing = refreshing.value, enabled = enabled.value,
                    onRefresh = { requests++; refreshing.value = true },
                    modifier = Modifier.size(320.dp).testTag("refresh")
                ) {
                    LazyColumn(Modifier.fillMaxSize()) {
                        items(20) { Box(Modifier.height(48.dp)) }
                    }
                }
            }
        }
        fun pull() {
            compose.onNodeWithTag("refresh").performTouchInput {
                swipe(Offset(centerX, height * .05f), Offset(centerX, height * .95f), 500)
            }
        }
        pull()
        compose.runOnIdle {
            assertEquals(0, requests)
            enabled.value = true
        }
        pull()
        compose.runOnIdle { assertEquals(1, requests) }
        pull()
        compose.runOnIdle { assertEquals(1, requests) }
    }
}
