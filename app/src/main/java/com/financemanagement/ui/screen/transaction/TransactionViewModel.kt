package com.financemanagement.ui.screen.transaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financemanagement.data.model.Category
import com.financemanagement.data.model.Transaction
import com.financemanagement.data.model.TransactionType
import com.financemanagement.data.repository.CategoryRepository
import com.financemanagement.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TransactionUiState(
    val transactions: List<Transaction> = emptyList(),
    val categories: List<Category> = emptyList(),
    val filterType: TransactionType? = null,
    val isLoading: Boolean = true
)

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _filterType = MutableStateFlow<TransactionType?>(null)

    val uiState: StateFlow<TransactionUiState> = combine(
        _filterType.flatMapLatest { filter ->
            if (filter == null) transactionRepository.getAllTransactions()
            else transactionRepository.getTransactionsByType(filter)
        },
        categoryRepository.getAllCategories(),
        _filterType
    ) { transactions, categories, filter ->
        TransactionUiState(
            transactions = transactions,
            categories = categories,
            filterType = filter,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TransactionUiState()
    )

    fun setFilter(type: TransactionType?) {
        _filterType.value = type
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            transactionRepository.deleteTransaction(transaction)
        }
    }
}
