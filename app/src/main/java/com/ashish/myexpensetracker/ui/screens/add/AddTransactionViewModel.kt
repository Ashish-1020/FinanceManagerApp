package com.ashish.myexpensetracker.ui.screens.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ashish.myexpensetracker.domain.model.Category
import com.ashish.myexpensetracker.domain.model.Transaction
import com.ashish.myexpensetracker.domain.model.TransactionType
import com.ashish.myexpensetracker.domain.repository.TransactionRepository
import com.ashish.myexpensetracker.domain.usecase.AddTransactionUseCase
import com.ashish.myexpensetracker.domain.usecase.UpdateTransactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class AddTransactionUiState(
    val title: String = "",
    val amount: String = "",
    val note: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val category: Category = Category.FOOD,
    val date: LocalDate = LocalDate.now(),
    val titleError: String? = null,
    val amountError: String? = null,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val isEditMode: Boolean = false
)

@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val addTransaction: AddTransactionUseCase,
    private val updateTransaction: UpdateTransactionUseCase,
    private val repository: TransactionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddTransactionUiState())
    val uiState: StateFlow<AddTransactionUiState> = _uiState.asStateFlow()

    fun loadTransaction(id: Long) {
        if (id <= 0L) return
        viewModelScope.launch {
            val transaction = repository.getTransactionById(id) ?: return@launch
            _uiState.update {
                it.copy(
                    title = transaction.title,
                    amount = transaction.amount.toString(),
                    note = transaction.note,
                    type = transaction.type,
                    category = transaction.category,
                    date = transaction.date,
                    isEditMode = true
                )
            }
        }
    }

    private var editingId: Long = -1L

    fun setEditingId(id: Long) { editingId = id }

    fun onTitleChange(v: String) = _uiState.update { it.copy(title = v, titleError = null) }
    fun onAmountChange(v: String) = _uiState.update { it.copy(amount = v, amountError = null) }
    fun onNoteChange(v: String) = _uiState.update { it.copy(note = v) }
    fun onTypeChange(v: TransactionType) = _uiState.update { it.copy(type = v) }
    fun onCategoryChange(v: Category) = _uiState.update { it.copy(category = v) }
    fun onDateChange(v: LocalDate) = _uiState.update { it.copy(date = v) }

    fun submit() {
        val state = _uiState.value
        var hasError = false

        if (state.title.isBlank()) {
            _uiState.update { it.copy(titleError = "Title is required") }
            hasError = true
        }
        val amountDouble = state.amount.toDoubleOrNull()
        if (amountDouble == null || amountDouble <= 0) {
            _uiState.update { it.copy(amountError = "Enter a valid amount") }
            hasError = true
        }
        if (hasError) return

        val transaction = Transaction(
            id = if (state.isEditMode) editingId else 0L,
            title = state.title.trim(),
            amount = amountDouble!!,
            type = state.type,
            category = state.category,
            date = state.date,
            note = state.note.trim()
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            if (state.isEditMode) updateTransaction(transaction)
            else addTransaction(transaction)
            _uiState.update { it.copy(isLoading = false, isSaved = true) }
        }
    }
}
