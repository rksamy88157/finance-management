package com.financemanagement.data.repository

import com.financemanagement.data.dao.TransactionDao
import com.financemanagement.data.model.Transaction
import com.financemanagement.data.model.TransactionType
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepository @Inject constructor(
    private val transactionDao: TransactionDao
) {
    fun getAllTransactions(): Flow<List<Transaction>> = transactionDao.getAllTransactions()

    fun getRecentTransactions(): Flow<List<Transaction>> = transactionDao.getRecentTransactions()

    fun getTransactionsByType(type: TransactionType): Flow<List<Transaction>> =
        transactionDao.getTransactionsByType(type)

    fun getTotalByTypeAndDateRange(type: TransactionType, startDate: Long, endDate: Long): Flow<Double> =
        transactionDao.getTotalByTypeAndDateRange(type, startDate, endDate)

    fun getSpentByCategoryAndDateRange(categoryId: Long, startDate: Long, endDate: Long): Flow<Double> =
        transactionDao.getSpentByCategoryAndDateRange(categoryId, startDate, endDate)

    suspend fun getTransactionById(id: Long): Transaction? = transactionDao.getTransactionById(id)

    suspend fun insertTransaction(transaction: Transaction): Long = transactionDao.insertTransaction(transaction)

    suspend fun updateTransaction(transaction: Transaction) = transactionDao.updateTransaction(transaction)

    suspend fun deleteTransaction(transaction: Transaction) = transactionDao.deleteTransaction(transaction)
}
