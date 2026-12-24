package com.finpulse.core.datastore

import com.finpulse.core.model.Currency
import com.finpulse.core.model.ThemeMode

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val defaultCurrency: Currency = Currency.RUB,
    val appLockEnabled: Boolean = false,
    val pinHash: String? = null,
    val biometricEnabled: Boolean = false,
    val userEmail: String? = null,
) {
    val isLoggedIn: Boolean get() = !userEmail.isNullOrBlank()
}
