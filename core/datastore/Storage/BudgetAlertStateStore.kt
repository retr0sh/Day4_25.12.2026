package com.finpulse.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.alertDataStore: DataStore<Preferences> by preferencesDataStore(name = "finpulse_budget_alerts")

@Singleton
class BudgetAlertStateStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun getNotifiedLevel(budgetId: Long, month: String): Int =
        try {
            context.alertDataStore.data
                .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
                .first()[key(budgetId, month)] ?: 0
        } catch (_: IOException) {
            0
        }

    suspend fun setNotifiedLevel(budgetId: Long, month: String, level: Int) {
        context.alertDataStore.edit { it[key(budgetId, month)] = level }
    }

    private fun key(budgetId: Long, month: String) = intPreferencesKey("notified_${budgetId}_$month")
}
