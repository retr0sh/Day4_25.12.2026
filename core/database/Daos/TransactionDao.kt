package com.finpulse.core.database.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.finpulse.core.database.entity.TransactionEntity
import com.finpulse.core.model.CategorySum
import com.finpulse.core.model.MonthlySum
import kotlinx.coroutines.flow.Flow

data class TransactionRow(
    @Embedded val transaction: TransactionEntity,
    val categoryTitle: String?,
    val categoryIcon: String?,
    val categoryColor: String?,
    val accountName: String,
    val accountColor: String,
    val accountCurrency: String,
    val transferAccountName: String?,
)

@Dao
interface TransactionDao {

    @Query(
        """
        SELECT t.*, c.title AS categoryTitle, c.iconName AS categoryIcon, c.colorHex AS categoryColor,
               a.name AS accountName, a.colorHex AS accountColor, a.currency AS accountCurrency,
               ta.name AS transferAccountName
        FROM transactions AS t
        INNER JOIN accounts AS a ON a.id = t.accountId
        LEFT JOIN categories AS c ON c.id = t.categoryId
        LEFT JOIN accounts AS ta ON ta.id = t.transferAccountId
        WHERE t.syncStatus != 'DELETED'
        ORDER BY t.timestamp DESC, t.id DESC
        LIMIT :limit
        """
    )
    fun observeRecent(limit: Int): Flow<List<TransactionRow>>

    @Query(
        """
        SELECT t.*, c.title AS categoryTitle, c.iconName AS categoryIcon, c.colorHex AS categoryColor,
               a.name AS accountName, a.colorHex AS accountColor, a.currency AS accountCurrency,
               ta.name AS transferAccountName
        FROM transactions AS t
        INNER JOIN accounts AS a ON a.id = t.accountId
        LEFT JOIN categories AS c ON c.id = t.categoryId
        LEFT JOIN accounts AS ta ON ta.id = t.transferAccountId
        WHERE t.syncStatus != 'DELETED'
          AND (:accountId IS NULL OR t.accountId = :accountId OR t.transferAccountId = :accountId)
          AND (:categoryId IS NULL OR t.categoryId = :categoryId)
          AND (:type IS NULL OR t.type = :type)
          AND (:query = '' OR t.note LIKE '%' || :query || '%' OR COALESCE(c.title, '') LIKE '%' || :query || '%')
        ORDER BY t.timestamp DESC, t.id DESC
        """
    )
    fun pagingSource(
        accountId: Long?,
        categoryId: Long?,
        type: String?,
        query: String,
    ): PagingSource<Int, TransactionRow>

    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    suspend fun getEntityById(id: Long): TransactionEntity?

    @Query(
        """
        SELECT t.*, c.title AS categoryTitle, c.iconName AS categoryIcon, c.colorHex AS categoryColor,
               a.name AS accountName, a.colorHex AS accountColor, a.currency AS accountCurrency,
               ta.name AS transferAccountName
        FROM transactions AS t
        INNER JOIN accounts AS a ON a.id = t.accountId
        LEFT JOIN categories AS c ON c.id = t.categoryId
        LEFT JOIN accounts AS ta ON ta.id = t.transferAccountId
        WHERE t.id = :id AND t.syncStatus != 'DELETED'
        LIMIT 1
        """
    )
    suspend fun getRowById(id: Long): TransactionRow?

    @Query(
        """
        SELECT t.*, c.title AS categoryTitle, c.iconName AS categoryIcon, c.colorHex AS categoryColor,
               a.name AS accountName, a.colorHex AS accountColor, a.currency AS accountCurrency,
               ta.name AS transferAccountName
        FROM transactions AS t
        INNER JOIN accounts AS a ON a.id = t.accountId
        LEFT JOIN categories AS c ON c.id = t.categoryId
        LEFT JOIN accounts AS ta ON ta.id = t.transferAccountId
        WHERE t.syncStatus != 'DELETED'
        ORDER BY t.timestamp DESC, t.id DESC
        """
    )
    suspend fun getAllRows(): List<TransactionRow>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<TransactionEntity>)

    @Query("UPDATE transactions SET syncStatus = 'DELETED', updatedAt = :now WHERE id = :id")
    suspend fun markDeleted(id: Long, now: Long)

    @Query("SELECT * FROM transactions WHERE syncStatus != 'SYNCED'")
    suspend fun getNotSynced(): List<TransactionEntity>

    @Query("UPDATE transactions SET syncStatus = 'SYNCED' WHERE syncStatus = 'PENDING'")
    suspend fun markPendingSynced()

    @Query("DELETE FROM transactions WHERE syncStatus = 'DELETED'")
    suspend fun deleteMarked()

    @Query("SELECT COUNT(*) FROM transactions WHERE (accountId = :accountId OR transferAccountId = :accountId) AND syncStatus != 'DELETED'")
    suspend fun countForAccount(accountId: Long): Int

    @Query(
        """
        SELECT COALESCE(SUM(amount), 0) FROM transactions
        WHERE type = :type AND syncStatus != 'DELETED'
          AND timestamp >= :from AND timestamp < :to
        """
    )
    fun observeSumByType(type: String, from: Long, to: Long): Flow<Long>

    @Query(
        """
        SELECT COALESCE(SUM(amount), 0) FROM transactions
        WHERE type = :type AND syncStatus != 'DELETED'
          AND timestamp >= :from AND timestamp < :to
        """
    )
    suspend fun getSumByType(type: String, from: Long, to: Long): Long

    @Query(
        """
        SELECT COALESCE(SUM(amount), 0) FROM transactions
        WHERE type = 'EXPENSE' AND syncStatus != 'DELETED'
          AND categoryId = :categoryId
          AND timestamp >= :from AND timestamp < :to
        """
    )
    suspend fun getExpenseForCategory(categoryId: Long, from: Long, to: Long): Long

    @Query(
        """
        SELECT categoryId, SUM(amount) AS total FROM transactions
        WHERE type = 'EXPENSE' AND syncStatus != 'DELETED'
          AND timestamp >= :from AND timestamp < :to
        GROUP BY categoryId
        ORDER BY total DESC
        """
    )
    suspend fun getExpenseSumsByCategory(from: Long, to: Long): List<CategorySum>

    @Query(
        """
        SELECT strftime('%Y-%m', timestamp / 1000, 'unixepoch', 'localtime') AS month,
               type, SUM(amount) AS total
        FROM transactions
        WHERE syncStatus != 'DELETED' AND timestamp >= :from AND timestamp < :to
        GROUP BY month, type
        """
    )
    suspend fun getMonthlySums(from: Long, to: Long): List<MonthlySum>
}
