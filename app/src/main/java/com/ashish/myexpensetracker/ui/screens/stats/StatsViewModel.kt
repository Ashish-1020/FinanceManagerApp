package com.ashish.myexpensetracker.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ashish.myexpensetracker.data.local.ThemePreferences
import com.ashish.myexpensetracker.domain.model.Category
import com.ashish.myexpensetracker.domain.model.Transaction
import com.ashish.myexpensetracker.domain.model.TransactionType
import com.ashish.myexpensetracker.domain.usecase.GetAllTransactionsUseCase
import com.ashish.myexpensetracker.domain.usecase.GetMonthlySummaryUseCase
import com.ashish.myexpensetracker.ui.components.currencychoser.convertFromInr
import com.ashish.myexpensetracker.ui.components.currencychoser.currencySymbol
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import java.time.LocalDate
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject

data class CategoryBreakdown(
    val category: Category,
    val total: Double,
    val percentage: Float
)

data class MonthlyExpenseSavings(
    val monthLabel: String,
    val expense: Double,
    val savings: Double
)

data class StatsUiState(
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val balance: Double = 0.0,
    val previousMonthBalance: Double = 0.0,
    val savingsDelta: Double = 0.0,
    val selectedCurrencyCode: String = "INR",
    val selectedCurrencySymbol: String = "₹",
    val monthlyExpenseSavings: List<MonthlyExpenseSavings> = emptyList(),
    val expenseBreakdown: List<CategoryBreakdown> = emptyList(),
    val incomeBreakdown: List<CategoryBreakdown> = emptyList(),
    val transactions: List<Transaction> = emptyList(),
    val isLoading: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class StatsViewModel @Inject constructor(
    private val getMonthlySummary: GetMonthlySummaryUseCase,
    private val getAllTransactions: GetAllTransactionsUseCase,
    private val themePreferences: ThemePreferences
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(LocalDate.now().withDayOfMonth(1))
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    private val monthlySummaryFlow = _selectedDate
        .flatMapLatest { date -> getMonthlySummary(date.year, date.monthValue) }

    private val previousMonthSummaryFlow = _selectedDate
        .flatMapLatest { date ->
            val previousMonthDate = date.minusMonths(1)
            getMonthlySummary(previousMonthDate.year, previousMonthDate.monthValue)
        }

    val uiState: StateFlow<StatsUiState> = combine(
        monthlySummaryFlow,
        previousMonthSummaryFlow,
        themePreferences.selectedCurrencyCode,
        getAllTransactions(),
        _selectedDate
    ) { summary, previousMonthSummary, selectedCurrencyCode, allTransactions, selectedDate ->
            val convertAmount: (Double) -> Double = { amountInInr ->
                convertFromInr(amountInInr, selectedCurrencyCode)
            }

            val convertedTransactions = summary.transactions.map { transaction ->
                transaction.copy(amount = convertAmount(transaction.amount))
            }

            val convertedIncome = convertAmount(summary.totalIncome)
            val convertedExpense = convertAmount(summary.totalExpense)
            val convertedBalance = convertAmount(summary.balance)
            val convertedPreviousMonthBalance = convertAmount(previousMonthSummary.balance)
            val expenseTotal = convertedExpense.takeIf { it > 0 } ?: 1.0
            val incomeTotal = convertedIncome.takeIf { it > 0 } ?: 1.0

            val expenseByCategory = convertedTransactions
                .filter { it.type == TransactionType.EXPENSE }
                .groupBy { it.category }
                .map { (cat, txns) ->
                    val total = txns.sumOf { it.amount }
                    CategoryBreakdown(cat, total, (total / expenseTotal * 100).toFloat())
                }
                .sortedByDescending { it.total }

            val incomeByCategory = convertedTransactions
                .filter { it.type == TransactionType.INCOME }
                .groupBy { it.category }
                .map { (cat, txns) ->
                    val total = txns.sumOf { it.amount }
                    CategoryBreakdown(cat, total, (total / incomeTotal * 100).toFloat())
                }
                .sortedByDescending { it.total }

            val selectedYear = selectedDate.year
            val monthlyExpenseSavings = (1..12).map { monthNumber ->
                val monthTransactions = allTransactions.filter {
                    it.date.year == selectedYear && it.date.monthValue == monthNumber
                }
                val monthIncome = monthTransactions
                    .filter { it.type == TransactionType.INCOME }
                    .sumOf { it.amount }
                val monthExpense = monthTransactions
                    .filter { it.type == TransactionType.EXPENSE }
                    .sumOf { it.amount }
                MonthlyExpenseSavings(
                    monthLabel = Month.of(monthNumber).getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                    expense = convertAmount(monthExpense),
                    savings = convertAmount((monthIncome - monthExpense).coerceAtLeast(0.0))
                )
            }

            StatsUiState(
                totalIncome = convertedIncome,
                totalExpense = convertedExpense,
                balance = convertedBalance,
                previousMonthBalance = convertedPreviousMonthBalance,
                savingsDelta = convertedBalance - convertedPreviousMonthBalance,
                selectedCurrencyCode = selectedCurrencyCode,
                selectedCurrencySymbol = currencySymbol(selectedCurrencyCode),
                monthlyExpenseSavings = monthlyExpenseSavings,
                expenseBreakdown = expenseByCategory,
                incomeBreakdown = incomeByCategory,
                transactions = convertedTransactions,
                isLoading = false
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatsUiState()
        )

    fun changeMonth(offset: Int) {
        val currentMonth = LocalDate.now().withDayOfMonth(1)
        _selectedDate.update {
            val candidate = it.plusMonths(offset.toLong()).withDayOfMonth(1)
            if (candidate.isAfter(currentMonth)) currentMonth else candidate
        }
    }
}
