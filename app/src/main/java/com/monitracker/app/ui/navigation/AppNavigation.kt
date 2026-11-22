package com.monitracker.app.ui.navigation

import android.net.Uri
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.runtime.LaunchedEffect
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
import com.monitracker.app.ui.category.CategoryTransactionsScreen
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
fun MoniTrackerApp(
    openTab: String? = null,
    onTabOpened: () -> Unit = {}
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    // Opened from a notification: jump straight to the requested tab
    // (e.g. tapping the spend report opens Transactions).
    LaunchedEffect(openTab) {
        if (openTab != null) {
            navController.navigate(openTab) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
            onTabOpened()
        }
    }

    Scaffold(
        bottomBar = {
            // Matches the system navigation bar color set in the XML theme,
            // so the app footer and the 3-button strip read as one surface.
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ) {
                bottomDestinations.forEach { destination ->
                    // A transaction detail page belongs to the Transactions tab:
                    // keep that tab highlighted and let its button pop back to
                    // the list instead of restoring the detail screen. The
                    // category view belongs to the Dashboard tab.
                    val onDetail = currentDestination?.route?.startsWith("transaction/") == true
                    val onCategoryView = currentDestination?.route?.startsWith("category/") == true
                    val selected = currentDestination?.hierarchy
                        ?.any { it.route == destination.route } == true ||
                        (onDetail && destination.route == "transactions") ||
                        (onCategoryView && destination.route == "dashboard")
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            if (selected) {
                                // Already inside this tab — drop any stacked
                                // screens (e.g. an open transaction) and show
                                // the tab's root list.
                                if (!navController.popBackStack(destination.route, inclusive = false)) {
                                    navController.navigate(destination.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            } else {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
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
            modifier = Modifier.padding(padding),
            // Snappy transitions: the default crossfade is ~700ms, which makes
            // opening a transaction feel slow. 150ms reads as instant.
            enterTransition = { fadeIn(tween(150)) },
            exitTransition = { fadeOut(tween(150)) },
            popEnterTransition = { fadeIn(tween(150)) },
            popExitTransition = { fadeOut(tween(150)) }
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
                    onOpenTransaction = { id -> navController.navigate("transaction/$id") },
                    onOpenCategory = { category, month ->
                        navController.navigate("category/${Uri.encode(category)}/$month")
                    }
                )
            }
            composable(
                route = "category/{category}/{month}",
                arguments = listOf(
                    navArgument("category") { type = NavType.StringType },
                    navArgument("month") { type = NavType.StringType }
                )
            ) {
                CategoryTransactionsScreen(
                    onBack = { navController.popBackStack() },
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
