package com.finpulse.feature.dashboard.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.finpulse.feature.dashboard.DashboardScreen
import kotlinx.serialization.Serializable

@Serializable
data object DashboardRoute

fun NavGraphBuilder.dashboardScreen(
    onAddTransaction: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTransactions: () -> Unit,
) {
    composable<DashboardRoute> {
        DashboardScreen(
            onAddTransaction = onAddTransaction,
            onOpenSettings = onOpenSettings,
            onOpenTransactions = onOpenTransactions,
        )
    }
}
