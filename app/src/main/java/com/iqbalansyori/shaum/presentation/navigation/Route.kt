package com.iqbalansyori.shaum.presentation.navigation

import kotlinx.serialization.Serializable

/**
 * Type-safe navigation destinations for the Shaum Tracker app.
 * Each destination is a serializable object so it can be used directly with
 * androidx.navigation.compose's type-safe [androidx.navigation.NavHost] APIs.
 */
sealed interface Route {
    @Serializable
    data object Splash : Route

    @Serializable
    data object Home : Route

    @Serializable
    data object Calendar : Route

    @Serializable
    data object Insights : Route

    @Serializable
    data object More : Route
}
