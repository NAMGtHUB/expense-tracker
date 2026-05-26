package com.nj2407.expensetracker.presentation.navigation

sealed class Screen(val route: String) {

    // ─── Root screens ─────────────────────────────
    data object Splash : Screen("splash")
    data object Auth : Screen("auth")

    // ─── Bottom nav screens ───────────────────────
    data object Dashboard : Screen("dashboard")
    data object Analytics : Screen("analytics")
    data object Settings : Screen("settings")

    // ─── Screens with arguments ───────────────────
    data object AddExpense : Screen("add_expense")

    data object EditExpense : Screen("edit_expense/{expenseId}") {
        // Build the route with the actual ID injected
        fun createRoute(expenseId: String) = "edit_expense/$expenseId"
    }
}
