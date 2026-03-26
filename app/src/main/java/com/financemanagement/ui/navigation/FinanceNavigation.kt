package com.financemanagement.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.financemanagement.ui.screen.budget.BudgetScreen
import com.financemanagement.ui.screen.category.CategoryScreen
import com.financemanagement.ui.screen.dashboard.DashboardScreen
import com.financemanagement.ui.screen.transaction.AddEditTransactionScreen
import com.financemanagement.ui.screen.transaction.TransactionListScreen

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val screen: Screen
)

@Composable
fun FinanceNavigation() {
    val navController = rememberNavController()

    val bottomNavItems = listOf(
        BottomNavItem("Dashboard", Icons.Filled.Home, Screen.Dashboard),
        BottomNavItem("Transactions", Icons.Filled.Receipt, Screen.TransactionList),
        BottomNavItem("Budget", Icons.Filled.AccountBalance, Screen.Budget),
        BottomNavItem("Categories", Icons.Filled.Category, Screen.Categories)
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                bottomNavItems.forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        selected = currentDestination?.hierarchy?.any { it.route == item.screen.route } == true,
                        onClick = {
                            navController.navigate(item.screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            contentPadding = innerPadding
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    onNavigateToTransactions = { navController.navigate(Screen.TransactionList.route) },
                    onNavigateToAddTransaction = { navController.navigate(Screen.AddEditTransaction.createRoute()) }
                )
            }
            composable(Screen.TransactionList.route) {
                TransactionListScreen(
                    onNavigateToAddTransaction = { navController.navigate(Screen.AddEditTransaction.createRoute()) },
                    onNavigateToEditTransaction = { id -> navController.navigate(Screen.AddEditTransaction.createRoute(id)) }
                )
            }
            composable(
                route = Screen.AddEditTransaction.route,
                arguments = listOf(navArgument("transactionId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                })
            ) { backStackEntry ->
                val transactionIdStr = backStackEntry.arguments?.getString("transactionId")
                val transactionId = transactionIdStr?.toLongOrNull()
                AddEditTransactionScreen(
                    transactionId = transactionId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Budget.route) {
                BudgetScreen()
            }
            composable(Screen.Categories.route) {
                CategoryScreen()
            }
        }
    }
}
