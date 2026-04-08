package com.ashish.myexpensetracker.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ashish.myexpensetracker.data.local.ThemePreferences
import com.ashish.myexpensetracker.domain.model.TransactionType
import com.ashish.myexpensetracker.domain.usecase.GetAllTransactionsUseCase
import com.ashish.myexpensetracker.ui.components.currencychoser.convertFromInr
import com.ashish.myexpensetracker.ui.components.currencychoser.currencySymbol
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import java.time.LocalDate
import javax.inject.Inject

data class ProfileUiState(
    val totalTransactions: Int = 0,
    val thisMonthTransactions: Int = 0,
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val selectedCurrencyCode: String = "INR",
    val selectedCurrencySymbol: String = "₹"
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getAllTransactions: GetAllTransactionsUseCase,
    private val themePreferences: ThemePreferences
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = combine(
        getAllTransactions(),
        themePreferences.selectedCurrencyCode
    ) { list, selectedCurrencyCode ->
            val now = LocalDate.now()
            val thisMonth = list.filter {
                it.date.year == now.year && it.date.monthValue == now.monthValue
            }
            val convertAmount: (Double) -> Double = { amountInInr ->
                convertFromInr(amountInInr, selectedCurrencyCode)
            }
            ProfileUiState(
                totalTransactions = list.size,
                thisMonthTransactions = thisMonth.size,
                totalIncome = convertAmount(list.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }),
                totalExpense = convertAmount(list.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }),
                selectedCurrencyCode = selectedCurrencyCode,
                selectedCurrencySymbol = currencySymbol(selectedCurrencyCode)
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ProfileUiState()
        )
}
