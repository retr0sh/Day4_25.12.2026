package com.finpulse.feature.analytics.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.finpulse.feature.analytics.AnalyticsScreen
import kotlinx.serialization.Serializable

@Serializable
data object AnalyticsRoute

fun NavGraphBuilder.analyticsScreen() {
    composable<AnalyticsRoute> {
        AnalyticsScreen()
    }
}
