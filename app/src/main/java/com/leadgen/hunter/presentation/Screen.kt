package com.leadgen.hunter.presentation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Dashboard : Screen("dashboard")
    object Settings : Screen("settings")
    object Details : Screen("details/{leadId}") {
        fun createRoute(leadId: String) = "details/$leadId"
    }
}