package com.finpulse.core.data.seed

import com.finpulse.core.database.dao.AccountDao
import com.finpulse.core.database.dao.CategoryDao
import com.finpulse.core.database.entity.AccountEntity
import com.finpulse.core.database.entity.CategoryEntity
import com.finpulse.core.model.CategoryType
import com.finpulse.core.model.Currency
import com.finpulse.core.model.SyncStatus
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DatabaseSeeder @Inject constructor(
    private val accountDao: AccountDao,
    private val categoryDao: CategoryDao,
) {
    suspend fun seedIfEmpty() {
        val now = System.currentTimeMillis()
        if (categoryDao.count() == 0) {
            categoryDao.upsertAll(defaultCategories().map { it.copy(updatedAt = now) })
        }
        if (accountDao.count() == 0) {
            accountDao.upsertAll(
                listOf(
                    AccountEntity(
                        name = "Наличные",
                        balance = 0L,
                        currency = Currency.RUB.isoCode,
                        colorHex = "#16A34A",
                        syncStatus = SyncStatus.SYNCED.name,
                        updatedAt = now,
                    ),
                    AccountEntity(
                        name = "Основная карта",
                        balance = 0L,
                        currency = Currency.RUB.isoCode,
                        colorHex = "#4F7CFF",
                        syncStatus = SyncStatus.SYNCED.name,
                        updatedAt = now,
                    ),
                ),
            )
        }
    }

    private fun defaultCategories(): List<CategoryEntity> = listOf(
        category("Продукты", CategoryType.EXPENSE, "groceries", "#FF6B6B"),
        category("Транспорт", CategoryType.EXPENSE, "transport", "#4ECDC4"),
        category("Жильё", CategoryType.EXPENSE, "home", "#5B8DEF"),
        category("Кафе и рестораны", CategoryType.EXPENSE, "cafe", "#FF9F1C"),
        category("Развлечения", CategoryType.EXPENSE, "entertainment", "#9B5DE5"),
        category("Здоровье", CategoryType.EXPENSE, "health", "#F15BB5"),
        category("Одежда", CategoryType.EXPENSE, "clothing", "#00BBF9"),
        category("Связь и интернет", CategoryType.EXPENSE, "communication", "#2EC4B6"),
        category("Прочее", CategoryType.EXPENSE, "other", "#8D99AE"),
        category("Зарплата", CategoryType.INCOME, "salary", "#2ECC71"),
        category("Фриланс", CategoryType.INCOME, "freelance", "#27AE60"),
        category("Подарки", CategoryType.INCOME, "gift", "#3498DB"),
        category("Прочие доходы", CategoryType.INCOME, "income_other", "#1ABC9C"),
    )

    private fun category(title: String, type: CategoryType, iconName: String, colorHex: String) =
        CategoryEntity(
            title = title,
            type = type.name,
            iconName = iconName,
            colorHex = colorHex,
            syncStatus = SyncStatus.SYNCED.name,
            updatedAt = 0L,
        )
}
