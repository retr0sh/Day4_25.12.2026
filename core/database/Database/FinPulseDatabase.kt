package com.finpulse.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.finpulse.core.database.dao.AccountDao
import com.finpulse.core.database.dao.BudgetDao
import com.finpulse.core.database.dao.CategoryDao
import com.finpulse.core.database.dao.TransactionDao
import com.finpulse.core.database.entity.AccountEntity
import com.finpulse.core.database.entity.BudgetEntity
import com.finpulse.core.database.entity.CategoryEntity
import com.finpulse.core.database.entity.TransactionEntity

@Database(
    entities = [AccountEntity::class, CategoryEntity::class, TransactionEntity::class, BudgetEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class FinPulseDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao

    companion object {
        private const val DB_NAME = "finpulse.db"

        fun build(context: Context): FinPulseDatabase =
            Room.databaseBuilder(context.applicationContext, FinPulseDatabase::class.java, DB_NAME)
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
    }
}
