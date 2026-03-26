package com.financemanagement.ui.screen.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financemanagement.data.model.Budget
import com.financemanagement.data.model.Category
import com.financemanagement.data.model.TransactionType
import com.financemanagement.data.repository.BudgetRepository
import com.financemanagement.data.repository.CategoryRepository
import com.financemanagement.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class BudgetWithSpending(
    val budget: Budget,
    val category: Category?,
    val spent: Double
) {
    val progress: Float get() = if (budget.amount > 0) (spent / budget.amount).toFloat().coerceAtLeast(0f) else 0f
    val remaining: Double get() = budget.amount - spent
}

data class BudgetUiState(
    val budgetsWithSpending: List<BudgetWithSpending> = emptyList(),
    val expenseCategories: List<Category> = emptyList(),
    val isLoading: Boolean = true,
    val showAddDialog: Boolean = false
)

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val categoryRepository: CategoryRepository,
    private val transactionRepository: TransactionRepository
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

    private val _showAddDialog = MutableStateFlow(false)

    val uiState: StateFlow<BudgetUiState> = combine(
        budgetRepository.getBudgetsByMonthYear(currentMonth, currentYear),
        categoryRepository.getCategoriesByType(TransactionType.EXPENSE),
        _showAddDialog
    ) { budgets, categories, showDialog ->
        val budgetsWithSpending = budgets.map { budget ->
            val spent = transactionRepository.getSpentByCategoryAndDateRange(
                budget.categoryId, startOfMonth, endOfMonth
            ).first()
            BudgetWithSpending(
                budget = budget,
                category = categories.find { it.id == budget.categoryId },
                spent = spent
            )
        }
        BudgetUiState(
            budgetsWithSpending = budgetsWithSpending,
            expenseCategories = categories,
            isLoading = false,
            showAddDialog = showDialog
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BudgetUiState()
    )

    fun showAddDialog() { _showAddDialog.value = true }
    fun hideAddDialog() { _showAddDialog.value = false }

    fun addBudget(categoryId: Long, amount: Double) {
        viewModelScope.launch {
            val existing = budgetRepository.getBudgetByCategoryAndMonthYear(categoryId, currentMonth, currentYear)
            if (existing != null) {
                budgetRepository.updateBudget(existing.copy(amount = amount))
            } else {
                budgetRepository.insertBudget(Budget(categoryId = categoryId, amount = amount, month = currentMonth, year = currentYear))
            }
            _showAddDialog.value = false
        }
    }

    fun deleteBudget(budget: Budget) {
        viewModelScope.launch { budgetRepository.deleteBudget(budget) }
    }
}
