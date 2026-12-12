package com.breakyuna.esjzone

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.breakyuna.esjzone.ui.designsystem.AppPageTabs
import com.breakyuna.esjzone.ui.designsystem.GlobalText
import com.breakyuna.esjzone.ui.designsystem.LocalReduceMotion
import kotlinx.coroutines.launch
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppPageTabsInstrumentedTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun tapsAndPagerSwipesKeepOneTabSelectedWithReducedMotion() {
        compose.setContent {
            val pager = rememberPagerState(pageCount = { 2 })
            val scope = rememberCoroutineScope()
            CompositionLocalProvider(LocalReduceMotion provides true) {
                Column(Modifier.width(280.dp)) {
                    AppPageTabs(
                        labels = listOf("Local", "Cloud"),
                        selected = pager.currentPage,
                        position = { pager.currentPage + pager.currentPageOffsetFraction }
                    ) { index -> scope.launch { pager.scrollToPage(index) } }
                    HorizontalPager(state = pager, modifier = Modifier.testTag("pages")) {
                        GlobalText(it.toString())
                    }
                }
            }
        }
        compose.onNodeWithText("Local").assertIsSelected()
        compose.onNodeWithText("Cloud").performClick().assertIsSelected()
        compose.onNodeWithText("Local").assertIsNotSelected()
        compose.onNodeWithTag("pages").performTouchInput { swipeRight() }
        compose.onNodeWithText("Local").assertIsSelected()
        compose.onNodeWithText("Cloud").assertIsNotSelected()
    }
}
