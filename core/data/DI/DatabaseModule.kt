package com.finpulse.core.data.db

import android.content.Context
import com.finpulse.core.database.FinPulseDatabase
import com.finpulse.core.database.dao.AccountDao
import com.finpulse.core.database.dao.BudgetDao
import com.finpulse.core.database.dao.CategoryDao
import com.finpulse.core.database.dao.TransactionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): FinPulseDatabase =
        FinPulseDatabase.build(context)

    @Provides
    fun provideAccountDao(db: FinPulseDatabase): AccountDao = db.accountDao()

    @Provides
    fun provideCategoryDao(db: FinPulseDatabase): CategoryDao = db.categoryDao()

    @Provides
    fun provideTransactionDao(db: FinPulseDatabase): TransactionDao = db.transactionDao()

    @Provides
    fun provideBudgetDao(db: FinPulseDatabase): BudgetDao = db.budgetDao()
}
