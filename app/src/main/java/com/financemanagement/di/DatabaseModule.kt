package com.financemanagement.di

import android.content.Context
import androidx.room.Room
import com.financemanagement.data.dao.BudgetDao
import com.financemanagement.data.dao.CategoryDao
import com.financemanagement.data.dao.TransactionDao
import com.financemanagement.data.database.FinanceDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideCoroutineScope(): CoroutineScope = CoroutineScope(SupervisorJob())

    @Provides
    @Singleton
    fun provideFinanceDatabase(
        @ApplicationContext context: Context,
        scope: CoroutineScope
    ): FinanceDatabase {
        return Room.databaseBuilder(
            context,
            FinanceDatabase::class.java,
            "finance_database"
        )
            .addCallback(FinanceDatabase.createCallback(scope))
            .build()
    }

    @Provides
    fun provideTransactionDao(database: FinanceDatabase): TransactionDao = database.transactionDao()

    @Provides
    fun provideCategoryDao(database: FinanceDatabase): CategoryDao = database.categoryDao()

    @Provides
    fun provideBudgetDao(database: FinanceDatabase): BudgetDao = database.budgetDao()
}
