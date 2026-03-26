package com.financemanagement.ui.screen.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financemanagement.data.model.Category
import com.financemanagement.data.model.TransactionType
import com.financemanagement.data.repository.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CategoryUiState(
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = true,
    val showAddDialog: Boolean = false,
    val editingCategory: Category? = null
)

@HiltViewModel
class CategoryViewModel @Inject constructor(
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _showAddDialog = MutableStateFlow(false)
    private val _editingCategory = MutableStateFlow<Category?>(null)

    val uiState: StateFlow<CategoryUiState> = combine(
        categoryRepository.getAllCategories(),
        _showAddDialog,
        _editingCategory
    ) { categories, showDialog, editing ->
        CategoryUiState(
            categories = categories,
            isLoading = false,
            showAddDialog = showDialog,
            editingCategory = editing
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CategoryUiState()
    )

    fun showAddDialog() { _showAddDialog.value = true }
    fun showEditDialog(category: Category) { _editingCategory.value = category; _showAddDialog.value = true }
    fun hideDialog() { _showAddDialog.value = false; _editingCategory.value = null }

    fun saveCategory(name: String, type: TransactionType, iconName: String, colorHex: String) {
        viewModelScope.launch {
            val editing = _editingCategory.value
            if (editing != null) {
                categoryRepository.updateCategory(editing.copy(name = name, type = type, iconName = iconName, colorHex = colorHex))
            } else {
                categoryRepository.insertCategory(Category(name = name, type = type, iconName = iconName, colorHex = colorHex))
            }
            hideDialog()
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch { categoryRepository.deleteCategory(category) }
    }
}
