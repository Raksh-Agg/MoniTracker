package com.monitracker.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.monitracker.app.ui.dashboard.DashboardScreen
import com.monitracker.app.ui.settings.SettingsScreen
import com.monitracker.app.ui.transactions.TransactionDetailScreen
import com.monitracker.app.ui.transactions.TransactionsScreen

data class TopLevelDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
)

val bottomDestinations = listOf(
    TopLevelDestination("dashboard", "Dashboard", Icons.Filled.Home),
    TopLevelDestination("transactions", "Transactions", Icons.Filled.ReceiptLong),
    TopLevelDestination("settings", "Settings", Icons.Filled.Settings)
)

@Composable
fun MoniTrackerApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        bottomBar = {
            // Matches the system navigation bar color set in the XML theme,
            // so the app footer and the 3-button strip read as one surface.
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ) {
                bottomDestinations.forEach { destination ->
                    val selected = currentDestination?.hierarchy
                        ?.any { it.route == destination.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(destination.icon, contentDescription = destination.label) },
                        label = { Text(destination.label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "dashboard",
            modifier = Modifier.padding(padding)
        ) {
            composable("dashboard") {
                DashboardScreen(
                    onNavigateToTransactions = {
                        navController.navigate("transactions") {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenTransaction = { id -> navController.navigate("transaction/$id") }
                )
            }
            composable("transactions") {
                TransactionsScreen(
                    onOpenTransaction = { id -> navController.navigate("transaction/$id") }
                )
            }
            composable(
                route = "transaction/{id}",
                arguments = listOf(
                    navArgument("id") { type = NavType.LongType }
                )
            ) {
                TransactionDetailScreen(onBack = { navController.popBackStack() })
            }
            composable("settings") {
                SettingsScreen()
            }
        }
    }
}
