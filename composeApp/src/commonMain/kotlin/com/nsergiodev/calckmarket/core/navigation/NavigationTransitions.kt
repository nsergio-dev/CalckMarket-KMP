package com.nsergiodev.calckmarket.core.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.ui.unit.IntOffset
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute

private fun spatialSpring(stiffness: Float = Spring.StiffnessMediumLow) =
    spring<IntOffset>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = stiffness
    )

private const val FADE_ENTER_MS = 220
private const val FADE_EXIT_MS = 160

enum class ScreenTransition {
    HORIZONTAL,
    VERTICAL_MODAL,
    FADE,
    NONE;

    fun enterTransition(): EnterTransition = when (this) {
        HORIZONTAL -> slideInHorizontally(
            initialOffsetX = { fullWidth -> (fullWidth * 0.25f).toInt() },
            animationSpec = spatialSpring()
        ) + fadeIn(
            animationSpec = tween(FADE_ENTER_MS)
        )

        VERTICAL_MODAL -> slideInVertically(
            initialOffsetY = { fullHeight -> (fullHeight * 0.20f).toInt() },
            animationSpec = spatialSpring()
        ) + fadeIn(
            animationSpec = tween(FADE_ENTER_MS)
        )

        FADE -> fadeIn(
            animationSpec = tween(FADE_ENTER_MS)
        )

        NONE -> EnterTransition.None
    }

    fun exitTransition(): ExitTransition = when (this) {
        HORIZONTAL -> slideOutHorizontally(
            targetOffsetX = { fullWidth -> -(fullWidth * 0.12f).toInt() },
            animationSpec = spatialSpring()
        ) + fadeOut(
            animationSpec = tween(FADE_EXIT_MS)
        )

        VERTICAL_MODAL -> fadeOut(
            targetAlpha = 0.94f,
            animationSpec = tween(FADE_ENTER_MS)
        )

        FADE -> fadeOut(
            animationSpec = tween(FADE_EXIT_MS)
        )

        NONE -> ExitTransition.None
    }

    fun popEnterTransition(): EnterTransition = when (this) {
        HORIZONTAL -> slideInHorizontally(
            initialOffsetX = { fullWidth -> -(fullWidth * 0.12f).toInt() },
            animationSpec = spatialSpring()
        ) + fadeIn(
            animationSpec = tween(FADE_ENTER_MS)
        )

        VERTICAL_MODAL -> fadeIn(
            initialAlpha = 0.94f,
            animationSpec = tween(FADE_ENTER_MS)
        )

        FADE -> fadeIn(
            animationSpec = tween(FADE_ENTER_MS)
        )

        NONE -> EnterTransition.None
    }

    fun popExitTransition(): ExitTransition = when (this) {
        HORIZONTAL -> slideOutHorizontally(
            targetOffsetX = { fullWidth -> (fullWidth * 0.25f).toInt() },
            animationSpec = spatialSpring(Spring.StiffnessMedium)
        ) + fadeOut(
            animationSpec = tween(FADE_EXIT_MS)
        )

        VERTICAL_MODAL -> slideOutVertically(
            targetOffsetY = { fullHeight -> (fullHeight * 0.18f).toInt() },
            animationSpec = spatialSpring(Spring.StiffnessMedium)
        ) + fadeOut(
            animationSpec = tween(FADE_EXIT_MS)
        )

        FADE -> fadeOut(
            animationSpec = tween(FADE_EXIT_MS)
        )

        NONE -> ExitTransition.None
    }
}

fun NavDestination.screenTransition(): ScreenTransition = when {
    hasRoute<Screens.AddProductScreen>() -> ScreenTransition.VERTICAL_MODAL
    hasRoute<Screens.TemplateEditor>() -> ScreenTransition.VERTICAL_MODAL
    hasRoute<Screens.PurchaseDetail>() -> ScreenTransition.HORIZONTAL
    hasRoute<Screens.Home>() -> ScreenTransition.FADE
    hasRoute<Screens.Templates>() -> ScreenTransition.FADE
    else -> ScreenTransition.HORIZONTAL
}
