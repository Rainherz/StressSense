package com.example.stresssense.ui.navigation

/**
 * Navigation routes for StressSense app
 */
sealed class NavRoutes(val route: String) {
    data object Home : NavRoutes("home")
    data object Chatbot : NavRoutes("chatbot")
    data object Stats : NavRoutes("stats")
    data object Advice : NavRoutes("advice")
    data object Settings : NavRoutes("settings")
    data object Onboarding : NavRoutes("onboarding")
    data object Permissions : NavRoutes("permissions")
}

/**
 * Bottom navigation items
 */
enum class BottomNavItem(
    val route: String,
    val title: String,
    val icon: String
) {
    HOME("home", "Inicio", "home"),
    STATS("stats", "Estadísticas", "bar_chart"),
    CHATBOT("chatbot", "Chat", "chat"),
    ADVICE("advice", "Consejos", "lightbulb"),
    SETTINGS("settings", "Ajustes", "settings")
}
