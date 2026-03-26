package com.financemanagement.ui.screen.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financemanagement.data.model.Category
import com.financemanagement.data.model.Transaction
import com.financemanagement.data.model.TransactionType
import com.financemanagement.data.repository.CategoryRepository
import com.financemanagement.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import java.util.Calendar
import javax.inject.Inject

data class DashboardUiState(
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val recentTransactions: List<Transaction> = emptyList(),
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = true
) {
    val balance: Double get() = totalIncome - totalExpense
}

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val calendar = Calendar.getInstance()
    private val currentMonth = calendar.get(Calendar.MONTH) + 1
    private val currentYear = calendar.get(Calendar.YEAR)

    private val startOfMonth: Long get() {
        val cal = Calendar.getInstance()
        cal.set(currentYear, currentMonth - 1, 1, 0, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private val endOfMonth: Long get() {
        val cal = Calendar.getInstance()
        cal.set(currentYear, currentMonth - 1, cal.getActualMaximum(Calendar.DAY_OF_MONTH), 23, 59, 59)
        cal.set(Calendar.MILLISECOND, 999)
        return cal.timeInMillis
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        transactionRepository.getTotalByTypeAndDateRange(TransactionType.INCOME, startOfMonth, endOfMonth),
        transactionRepository.getTotalByTypeAndDateRange(TransactionType.EXPENSE, startOfMonth, endOfMonth),
        transactionRepository.getRecentTransactions(),
        categoryRepository.getAllCategories()
    ) { income, expense, recent, categories ->
        DashboardUiState(
            totalIncome = income,
            totalExpense = expense,
            recentTransactions = recent,
            categories = categories,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState()
    )
}
