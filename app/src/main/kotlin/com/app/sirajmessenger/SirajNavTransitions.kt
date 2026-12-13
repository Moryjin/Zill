package com.app.sirajmessenger

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.navigation.NavBackStackEntry
import com.app.sirajmessenger.ui.components.SirajMotion

internal object SirajNavTransitions {
    fun AnimatedContentTransitionScope<NavBackStackEntry>.enterTransition(
        tabRoutes: Set<String>,
        modalRoutes: Set<String>,
        isRtl: Boolean,
    ): EnterTransition {
        val from = initialState.destination.route
        val to = targetState.destination.route
        if (from in tabRoutes && to in tabRoutes) {
            return fadeIn(tween(SirajMotion.TAB_ENTER_MS, easing = SirajMotion.EaseOut)) +
                scaleIn(
                    initialScale = 0.99f,
                    animationSpec = tween(SirajMotion.TAB_ENTER_MS, easing = SirajMotion.EaseOut),
                )
        }
        if (to in modalRoutes) {
            return slideInVertically(
                animationSpec = tween(SirajMotion.PUSH_ENTER_MS, easing = SirajMotion.NavCurve),
                initialOffsetY = { (it * 0.06f).toInt() },
            ) + fadeIn(tween(180, easing = SirajMotion.EaseOut))
        }
        val sign = if (isRtl) -1 else 1
        return slideInHorizontally(
            animationSpec = tween(SirajMotion.PUSH_ENTER_MS, easing = SirajMotion.NavCurve),
            initialOffsetX = { (it * 0.22f * sign).toInt() },
        ) + fadeIn(tween(170, easing = SirajMotion.EaseOut))
    }

    fun AnimatedContentTransitionScope<NavBackStackEntry>.exitTransition(
        tabRoutes: Set<String>,
        modalRoutes: Set<String>,
        isRtl: Boolean,
    ): ExitTransition {
        val from = initialState.destination.route
        val to = targetState.destination.route
        if (from in tabRoutes && to in tabRoutes) {
            return fadeOut(tween(SirajMotion.TAB_EXIT_MS, easing = SirajMotion.EaseOut))
        }
        if (to in modalRoutes) {
            return scaleOut(
                targetScale = 0.98f,
                animationSpec = tween(SirajMotion.PUSH_EXIT_MS, easing = SirajMotion.NavCurve),
            ) + fadeOut(tween(150, easing = SirajMotion.EaseOut))
        }
        val sign = if (isRtl) 1 else -1
        return slideOutHorizontally(
            animationSpec = tween(SirajMotion.PUSH_EXIT_MS, easing = SirajMotion.NavCurve),
            targetOffsetX = { (it * 0.10f * sign).toInt() },
        ) + fadeOut(tween(150, easing = SirajMotion.EaseOut))
    }

    fun AnimatedContentTransitionScope<NavBackStackEntry>.popEnterTransition(
        tabRoutes: Set<String>,
        modalRoutes: Set<String>,
        isRtl: Boolean,
    ): EnterTransition {
        val from = initialState.destination.route
        val to = targetState.destination.route
        if (from in tabRoutes && to in tabRoutes) {
            return fadeIn(tween(SirajMotion.TAB_ENTER_MS, easing = SirajMotion.EaseOut))
        }
        if (from in modalRoutes) {
            return scaleIn(
                initialScale = 0.98f,
                animationSpec = tween(SirajMotion.PUSH_EXIT_MS, easing = SirajMotion.NavCurve),
            ) + fadeIn(tween(150, easing = SirajMotion.EaseOut))
        }
        val sign = if (isRtl) 1 else -1
        return slideInHorizontally(
            animationSpec = tween(SirajMotion.PUSH_EXIT_MS, easing = SirajMotion.NavCurve),
            initialOffsetX = { (it * 0.10f * sign).toInt() },
        ) + fadeIn(tween(160, easing = SirajMotion.EaseOut))
    }

    fun AnimatedContentTransitionScope<NavBackStackEntry>.popExitTransition(
        tabRoutes: Set<String>,
        modalRoutes: Set<String>,
        isRtl: Boolean,
    ): ExitTransition {
        val from = initialState.destination.route
        val to = targetState.destination.route
        if (from in tabRoutes && to in tabRoutes) {
            return fadeOut(tween(SirajMotion.TAB_EXIT_MS, easing = SirajMotion.EaseOut))
        }
        if (from in modalRoutes) {
            return slideOutVertically(
                animationSpec = tween(SirajMotion.PUSH_EXIT_MS, easing = SirajMotion.NavCurve),
                targetOffsetY = { (it * 0.06f).toInt() },
            ) + fadeOut(tween(150, easing = SirajMotion.EaseOut))
        }
        val sign = if (isRtl) -1 else 1
        return slideOutHorizontally(
            animationSpec = tween(SirajMotion.PUSH_EXIT_MS, easing = SirajMotion.NavCurve),
            targetOffsetX = { (it * 0.22f * sign).toInt() },
        ) + fadeOut(tween(150, easing = SirajMotion.EaseOut))
    }
}
