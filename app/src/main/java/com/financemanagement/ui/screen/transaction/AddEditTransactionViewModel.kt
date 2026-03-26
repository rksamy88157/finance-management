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

data class AddEditTransactionUiState(
    val title: String = "",
    val amount: String = "",
    val selectedType: TransactionType = TransactionType.EXPENSE,
    val selectedCategory: Category? = null,
    val note: String = "",
    val categories: List<Category> = emptyList(),
    val isSaved: Boolean = false,
    val titleError: String? = null,
    val amountError: String? = null,
    val categoryError: String? = null
)

@HiltViewModel
class AddEditTransactionViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditTransactionUiState())
    val uiState: StateFlow<AddEditTransactionUiState> = _uiState.asStateFlow()

    private var editingTransactionId: Long? = null

    init {
        viewModelScope.launch {
            categoryRepository.getAllCategories().collect { categories ->
                _uiState.update { it.copy(categories = categories) }
            }
        }
    }

    fun loadTransaction(id: Long) {
        viewModelScope.launch {
            val transaction = transactionRepository.getTransactionById(id) ?: return@launch
            editingTransactionId = id
            val categories = _uiState.value.categories
            val category = categories.find { it.id == transaction.categoryId }
            _uiState.update {
                it.copy(
                    title = transaction.title,
                    amount = transaction.amount.toString(),
                    selectedType = transaction.type,
                    selectedCategory = category,
                    note = transaction.note
                )
            }
        }
    }

    fun updateTitle(value: String) = _uiState.update { it.copy(title = value, titleError = null) }
    fun updateAmount(value: String) = _uiState.update { it.copy(amount = value, amountError = null) }
    fun updateType(value: TransactionType) = _uiState.update { it.copy(selectedType = value, selectedCategory = null) }
    fun updateCategory(value: Category) = _uiState.update { it.copy(selectedCategory = value, categoryError = null) }
    fun updateNote(value: String) = _uiState.update { it.copy(note = value) }

    fun saveTransaction() {
        val state = _uiState.value
        var hasError = false

        if (state.title.isBlank()) {
            _uiState.update { it.copy(titleError = "Title is required") }
            hasError = true
        }
        val amount = state.amount.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            _uiState.update { it.copy(amountError = "Enter a valid amount") }
            hasError = true
        }
        if (state.selectedCategory == null) {
            _uiState.update { it.copy(categoryError = "Please select a category") }
            hasError = true
        }
        if (hasError) return

        viewModelScope.launch {
            val transaction = Transaction(
                id = editingTransactionId ?: 0,
                title = state.title.trim(),
                amount = amount!!,
                type = state.selectedType,
                categoryId = state.selectedCategory!!.id,
                note = state.note.trim()
            )
            if (editingTransactionId == null) {
                transactionRepository.insertTransaction(transaction)
            } else {
                transactionRepository.updateTransaction(transaction)
            }
            _uiState.update { it.copy(isSaved = true) }
        }
    }
}
