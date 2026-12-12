package com.breakyuna.esjzone.ui.reader

import androidx.compose.runtime.Composable
import com.breakyuna.esjzone.ui.designsystem.LocalReduceMotion
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.ui.unit.IntOffset
import com.breakyuna.esjzone.ui.designsystem.AppMotion

internal object ReaderChromeMotion {
    private val enterOffset = AppMotion.spatialDefault<IntOffset>()
    private val exitOffset = AppMotion.spatialFast<IntOffset>()
    private val slideTopIn = slideInVertically(enterOffset) { -it } + fadeIn(AppMotion.effectsDefault())
    private val slideTopOut = slideOutVertically(exitOffset) { -it } + fadeOut(tween(AppMotion.fadeThroughExit))
    private val slideBottomIn = slideInVertically(enterOffset) { it } + fadeIn(AppMotion.effectsDefault())
    private val slideBottomOut =
        slideOutVertically(exitOffset) { it } + fadeOut(tween(AppMotion.fadeThroughExit))

    val topEnter: EnterTransition
        @Composable get() = if (LocalReduceMotion.current) EnterTransition.None else slideTopIn
    val topExit: ExitTransition
        @Composable get() = if (LocalReduceMotion.current) ExitTransition.None else slideTopOut
    val bottomEnter: EnterTransition
        @Composable get() = if (LocalReduceMotion.current) EnterTransition.None else slideBottomIn
    val bottomExit: ExitTransition
        @Composable get() = if (LocalReduceMotion.current) ExitTransition.None else slideBottomOut
}
