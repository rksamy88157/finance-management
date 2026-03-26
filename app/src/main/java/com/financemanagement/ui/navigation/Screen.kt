package com.financemanagement.ui.navigation

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object TransactionList : Screen("transaction_list")
    object AddEditTransaction : Screen("add_edit_transaction?transactionId={transactionId}") {
        fun createRoute(transactionId: Long? = null): String {
            return if (transactionId != null) "add_edit_transaction?transactionId=$transactionId"
            else "add_edit_transaction"
        }
    }
    object Budget : Screen("budget")
    object Categories : Screen("categories")
}
