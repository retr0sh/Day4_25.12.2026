package com.finpulse.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.finpulse.core.database.entity.AccountEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {

    @Query("SELECT * FROM accounts WHERE syncStatus != 'DELETED' ORDER BY id ASC")
    fun observeActive(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts WHERE syncStatus != 'DELETED' ORDER BY id ASC")
    suspend fun getActive(): List<AccountEntity>

    @Query("SELECT * FROM accounts WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): AccountEntity?

    @Query("SELECT * FROM accounts WHERE syncStatus != 'SYNCED'")
    suspend fun getNotSynced(): List<AccountEntity>

    @Query("SELECT COUNT(*) FROM accounts")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: AccountEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<AccountEntity>)

    @Query("UPDATE accounts SET balance = balance + :delta, syncStatus = :syncStatus, updatedAt = :now WHERE id = :id")
    suspend fun applyDelta(id: Long, delta: Long, syncStatus: String, now: Long)

    @Query("UPDATE accounts SET name = :name, currency = :currency, colorHex = :colorHex, syncStatus = 'PENDING', updatedAt = :now WHERE id = :id")
    suspend fun updateMeta(id: Long, name: String, currency: String, colorHex: String, now: Long)

    @Query("UPDATE accounts SET syncStatus = 'DELETED', updatedAt = :now WHERE id = :id")
    suspend fun markDeleted(id: Long, now: Long)

    @Query("UPDATE accounts SET syncStatus = 'SYNCED' WHERE syncStatus = 'PENDING'")
    suspend fun markPendingSynced()

    @Query("DELETE FROM accounts WHERE syncStatus = 'DELETED'")
    suspend fun deleteMarked()
}
