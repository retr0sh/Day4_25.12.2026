package com.finpulse.core.common

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.finpulse.core.model.Currency
import com.finpulse.core.model.MoneyFormatter
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    init {
        createChannel()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_BUDGET,
                "Бюджеты",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Предупреждения о достижении лимитов расходов"
            }
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    fun canPostNotifications(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    fun notifyBudgetAlert(
        categoryTitle: String,
        spent: Long,
        limit: Long,
        percent: Int,
        currency: Currency = Currency.RUB,
    ): Boolean {
        if (!canPostNotifications()) return false
        val title = if (percent >= 100) {
            "Лимит превышен: $categoryTitle"
        } else {
            "Израсходовано $percent% лимита: $categoryTitle"
        }
        val text = "Потрачено ${MoneyFormatter.format(spent, currency)} из ${MoneyFormatter.format(limit, currency)}"
        val notification = NotificationCompat.Builder(context, CHANNEL_BUDGET)
            .setSmallIcon(android.R.drawable.stat_notify_error)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        return try {
            NotificationManagerCompat.from(context).notify(categoryTitle.hashCode(), notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    companion object {
        const val CHANNEL_BUDGET = "budget_alerts"
    }
}
