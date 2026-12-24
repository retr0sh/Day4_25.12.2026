package com.finpulse.app.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.finpulse.feature.analytics.navigation.AnalyticsRoute
import com.finpulse.feature.analytics.navigation.analyticsScreen
import com.finpulse.feature.budgets.navigation.BudgetsRoute
import com.finpulse.feature.budgets.navigation.budgetsScreen
import com.finpulse.feature.dashboard.navigation.DashboardRoute
import com.finpulse.feature.dashboard.navigation.dashboardScreen
import com.finpulse.feature.settings.navigation.AuthRoute
import com.finpulse.feature.settings.navigation.SettingsRoute
import com.finpulse.feature.settings.navigation.authScreen
import com.finpulse.feature.settings.navigation.settingsScreen
import com.finpulse.feature.transactions.AddTransactionSheet
import com.finpulse.feature.transactions.navigation.TransactionsRoute
import com.finpulse.feature.transactions.navigation.transactionsScreen

private data class BottomTab(
    val route: Any,
    val label: String,
    val icon: ImageVector,
)

@Composable
fun FinPulseRoot() {
    val navController = rememberNavController()
    var showAddSheet by remember { mutableStateOf(false) }
    var editingTransactionId by remember { mutableStateOf<Long?>(null) }

    val tabs = remember {
        listOf(
            BottomTab(DashboardRoute, "Главная", Icons.Rounded.Home),
            BottomTab(TransactionsRoute, "Операции", Icons.Rounded.SwapVert),
            BottomTab(BudgetsRoute, "Бюджеты", Icons.Rounded.Savings),
            BottomTab(AnalyticsRoute, "Аналитика", Icons.Rounded.BarChart),
        )
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val showBottomBar = tabs.any { tab -> currentDestination?.hasRoute(tab.route::class) == true }

    val navigateToTab: (Any) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentDestination?.hasRoute(tab.route::class) == true,
                            onClick = { navigateToTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = DashboardRoute,
            modifier = Modifier.padding(padding),
        ) {
            dashboardScreen(
                onAddTransaction = {
                    editingTransactionId = null
                    showAddSheet = true
                },
                onOpenSettings = { navController.navigate(SettingsRoute) },
                onOpenTransactions = { navigateToTab(TransactionsRoute) },
            )
            transactionsScreen(
                onEditTransaction = { id ->
                    editingTransactionId = id
                    showAddSheet = true
                },
            )
            budgetsScreen()
            analyticsScreen()
            settingsScreen(
                onBack = { navController.popBackStack() },
                onOpenAuth = { navController.navigate(AuthRoute) },
            )
            authScreen(onBack = { navController.popBackStack() })
        }
    }

    if (showAddSheet) {
        AddTransactionSheet(
            transactionId = editingTransactionId,
            onDismiss = {
                showAddSheet = false
                editingTransactionId = null
            },
        )
    }
}
