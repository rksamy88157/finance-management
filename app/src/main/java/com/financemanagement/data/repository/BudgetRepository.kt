package com.financemanagement.data.repository

import com.financemanagement.data.dao.BudgetDao
import com.financemanagement.data.model.Budget
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BudgetRepository @Inject constructor(
    private val budgetDao: BudgetDao
) {
    fun getBudgetsByMonthYear(month: Int, year: Int): Flow<List<Budget>> =
        budgetDao.getBudgetsByMonthYear(month, year)

    suspend fun getBudgetByCategoryAndMonthYear(categoryId: Long, month: Int, year: Int): Budget? =
        budgetDao.getBudgetByCategoryAndMonthYear(categoryId, month, year)

    suspend fun insertBudget(budget: Budget): Long = budgetDao.insertBudget(budget)

    suspend fun updateBudget(budget: Budget) = budgetDao.updateBudget(budget)

    suspend fun deleteBudget(budget: Budget) = budgetDao.deleteBudget(budget)
}
