package com.finpulse.feature.transactions.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.finpulse.feature.transactions.TransactionsListScreen
import kotlinx.serialization.Serializable

@Serializable
data object TransactionsRoute

fun NavGraphBuilder.transactionsScreen(
    onEditTransaction: (Long) -> Unit,
) {
    composable<TransactionsRoute> {
        TransactionsListScreen(onEditTransaction = onEditTransaction)
    }
}
