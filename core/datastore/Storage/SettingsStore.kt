package com.finpulse.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.finpulse.core.model.Currency
import com.finpulse.core.model.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "finpulse_settings")

@Singleton
class SettingsStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    val settings: Flow<UserSettings> = context.settingsDataStore.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { prefs ->
            UserSettings(
                themeMode = prefs[KEY_THEME]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
                defaultCurrency = Currency.fromCode(prefs[KEY_CURRENCY]),
                appLockEnabled = prefs[KEY_APP_LOCK] ?: false,
                pinHash = prefs[KEY_PIN_HASH],
                biometricEnabled = prefs[KEY_BIOMETRIC] ?: false,
                userEmail = prefs[KEY_USER_EMAIL],
            )
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { it[KEY_THEME] = mode.name }
    }

    suspend fun setDefaultCurrency(currency: Currency) {
        context.settingsDataStore.edit { it[KEY_CURRENCY] = currency.isoCode }
    }

    suspend fun setAppLockEnabled(enabled: Boolean) {
        context.settingsDataStore.edit {
            it[KEY_APP_LOCK] = enabled
            if (!enabled) it[KEY_BIOMETRIC] = false
        }
    }

    suspend fun setPinHash(hash: String?) {
        context.settingsDataStore.edit {
            if (hash == null) it.remove(KEY_PIN_HASH) else it[KEY_PIN_HASH] = hash
        }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_BIOMETRIC] = enabled }
    }

    suspend fun setUserEmail(email: String?) {
        context.settingsDataStore.edit {
            if (email == null) it.remove(KEY_USER_EMAIL) else it[KEY_USER_EMAIL] = email
        }
    }

    private companion object {
        val KEY_THEME = stringPreferencesKey("theme_mode")
        val KEY_CURRENCY = stringPreferencesKey("default_currency")
        val KEY_APP_LOCK = booleanPreferencesKey("app_lock_enabled")
        val KEY_PIN_HASH = stringPreferencesKey("pin_hash")
        val KEY_BIOMETRIC = booleanPreferencesKey("biometric_enabled")
        val KEY_USER_EMAIL = stringPreferencesKey("user_email")
    }
}
