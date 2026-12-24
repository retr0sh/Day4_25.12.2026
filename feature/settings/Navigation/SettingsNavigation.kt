package com.finpulse.feature.settings.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.finpulse.feature.settings.AuthScreen
import com.finpulse.feature.settings.SettingsScreen
import kotlinx.serialization.Serializable

@Serializable
data object SettingsRoute

@Serializable
data object AuthRoute

fun NavGraphBuilder.settingsScreen(
    onBack: () -> Unit,
    onOpenAuth: () -> Unit,
) {
    composable<SettingsRoute> {
        SettingsScreen(onBack = onBack, onOpenAuth = onOpenAuth)
    }
}

fun NavGraphBuilder.authScreen(
    onBack: () -> Unit,
) {
    composable<AuthRoute> {
        AuthScreen(onBack = onBack)
    }
}
