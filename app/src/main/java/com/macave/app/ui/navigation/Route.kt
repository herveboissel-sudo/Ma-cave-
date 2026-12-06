package com.macave.app.ui.navigation

sealed class Route(val route: String, val label: String) {
    data object List : Route("list", "Ma cave")
    data object Stats : Route("stats", "Statistiques")
}
