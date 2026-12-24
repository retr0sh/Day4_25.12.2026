package com.finpulse.core.database.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.finpulse.core.database.entity.BudgetEntity
import kotlinx.coroutines.flow.Flow

data class BudgetStatusRow(
    @Embedded val budget: BudgetEntity,
    val categoryTitle: String?,
    val categoryIcon: String?,
    val categoryColor: String?,
    val spent: Long,
)

@Dao
interface BudgetDao {

    @Query(
        """
        SELECT b.*, c.title AS categoryTitle, c.iconName AS categoryIcon, c.colorHex AS categoryColor,
               (SELECT COALESCE(SUM(t.amount), 0) FROM transactions AS t
                 WHERE t.categoryId = b.categoryId AND t.type = 'EXPENSE' AND t.syncStatus != 'DELETED'
                   AND t.timestamp >= :from AND t.timestamp < :to) AS spent
        FROM budgets AS b
        LEFT JOIN categories AS c ON c.id = b.categoryId
        WHERE b.periodMonth = :month AND b.syncStatus != 'DELETED'
        ORDER BY c.title ASC
        """
    )
    fun observeStatuses(month: String, from: Long, to: Long): Flow<List<BudgetStatusRow>>

    @Query("SELECT * FROM budgets WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): BudgetEntity?

    @Query("SELECT * FROM budgets WHERE categoryId = :categoryId AND periodMonth = :month AND syncStatus != 'DELETED' LIMIT 1")
    suspend fun getForCategoryAndMonth(categoryId: Long, month: String): BudgetEntity?

    @Query("SELECT * FROM budgets WHERE syncStatus != 'SYNCED'")
    suspend fun getNotSynced(): List<BudgetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: BudgetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<BudgetEntity>)

    @Query("UPDATE budgets SET syncStatus = 'DELETED', updatedAt = :now WHERE id = :id")
    suspend fun markDeleted(id: Long, now: Long)

    @Query("UPDATE budgets SET syncStatus = 'SYNCED' WHERE syncStatus = 'PENDING'")
    suspend fun markPendingSynced()

    @Query("DELETE FROM budgets WHERE syncStatus = 'DELETED'")
    suspend fun deleteMarked()
}
