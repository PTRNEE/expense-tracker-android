package com.pattarinee.smartexpensetracker.navigation

sealed class Screen(val route: String) {

    object Home : Screen("home")
    object Transactions : Screen("transactions")
    object Add : Screen("add")
    object Statistics : Screen("statistics")
    object Settings : Screen("settings")

    object Dashboard : Screen("dashboard")

    object AddIncome : Screen("add_income")

    object AddExpense : Screen("add_expense")

}