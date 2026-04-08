package com.ashish.myexpensetracker.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ashish.myexpensetracker.data.local.ThemePreferences
import com.ashish.myexpensetracker.domain.model.TransactionType
import com.ashish.myexpensetracker.domain.model.Transaction
import com.ashish.myexpensetracker.domain.usecase.DeleteTransactionUseCase
import com.ashish.myexpensetracker.domain.usecase.GetMonthlySummaryUseCase
import com.ashish.myexpensetracker.ui.components.currencychoser.Currency
import com.ashish.myexpensetracker.ui.components.currencychoser.convertFromInr
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class ExpenseSlice(
    val label: String,
    val amount: Float,
    val colorHex: Long
)

data class HomeUiState(
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val balance: Double = 0.0,
    val transactions: List<Transaction> = emptyList(),
    val expenseSlices: List<ExpenseSlice> = emptyList(),
    val currencyOptions: List<Currency> = emptyList(),
    val selectedCurrency: Currency? = null,
    val showCurrencySheet: Boolean = false,
    val isLoading: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getMonthlySummary: GetMonthlySummaryUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val themePreferences: ThemePreferences
) : ViewModel() {

    private val defaultCurrencies = listOf(
        Currency("INR", "Indian Rupee", "🇮🇳"),
        Currency("USD", "US Dollar", "🇺🇸"),
        Currency("EUR", "Euro", "🇪🇺"),
        Currency("GBP", "British Pound", "🇬🇧"),
        Currency("CAD", "Canadian Dollar", "🇨🇦"),
        Currency("AUD", "Australian Dollar", "🇦🇺"),
        Currency("JPY", "Japanese Yen", "🇯🇵"),
        Currency("SGD", "Singapore Dollar", "🇸🇬")
    )

    private val _selectedDate = MutableStateFlow(LocalDate.now().withDayOfMonth(1))
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    private val _currencyOptions = MutableStateFlow(defaultCurrencies)
    private val _showCurrencySheet = MutableStateFlow(false)
    private val selectedCurrencyCode: Flow<String> = themePreferences.selectedCurrencyCode

    private val monthlySummaryFlow = _selectedDate
        .flatMapLatest { date ->
            getMonthlySummary(date.year, date.monthValue)
        }

    val uiState: StateFlow<HomeUiState> = combine(
        monthlySummaryFlow,
        _currencyOptions,
        selectedCurrencyCode,
        _showCurrencySheet
    ) { summary, currencyOptions, selectedCurrencyCode, showCurrencySheet ->
        val selectedCurrency = currencyOptions.firstOrNull { it.code == selectedCurrencyCode }
            ?: currencyOptions.firstOrNull()

        val targetCurrencyCode = selectedCurrency?.code ?: "INR"
        val convertAmount: (Double) -> Double = { amountInInr ->
            convertFromInr(amountInInr, targetCurrencyCode)
        }

        val convertedTransactions = summary.transactions.map { transaction ->
            transaction.copy(amount = convertAmount(transaction.amount))
        }

        val expenseSlices = convertedTransactions
            .asSequence()
            .filter { it.type == TransactionType.EXPENSE }
            .groupBy { it.category }
            .map { (category, transactions) ->
                ExpenseSlice(
                    label = category.label,
                    amount = transactions.sumOf { it.amount }.toFloat(),
                    colorHex = category.colorHex
                )
            }
            .sortedByDescending { it.amount }
            .toList()

            HomeUiState(
                totalIncome = convertAmount(summary.totalIncome),
                totalExpense = convertAmount(summary.totalExpense),
                balance = convertAmount(summary.balance),
                transactions = convertedTransactions,
                expenseSlices = expenseSlices,
                currencyOptions = currencyOptions,
                selectedCurrency = selectedCurrency,
                showCurrencySheet = showCurrencySheet,
                isLoading = false
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState()
        )

    fun changeMonth(offset: Int) {
        val currentMonth = LocalDate.now().withDayOfMonth(1)
        _selectedDate.update {
            val candidate = it.plusMonths(offset.toLong()).withDayOfMonth(1)
            if (candidate.isAfter(currentMonth)) currentMonth else candidate
        }
    }

    fun setSelectedMonthYear(date: LocalDate) {
        val currentMonth = LocalDate.now().withDayOfMonth(1)
        val requestedMonth = date.withDayOfMonth(1)
        _selectedDate.value = if (requestedMonth.isAfter(currentMonth)) currentMonth else requestedMonth
    }

    fun openCurrencySheet() {
        _showCurrencySheet.value = true
    }

    fun closeCurrencySheet() {
        _showCurrencySheet.value = false
    }

    fun selectCurrency(currency: Currency) {
        viewModelScope.launch {
            themePreferences.setSelectedCurrencyCode(currency.code)
        }
        _showCurrencySheet.value = false
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            deleteTransactionUseCase(transaction)
        }
    }
}
