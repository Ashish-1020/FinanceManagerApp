package com.ashish.myexpensetracker.domain.usecase

import com.ashish.myexpensetracker.domain.model.Transaction
import com.ashish.myexpensetracker.domain.model.TransactionType
import com.ashish.myexpensetracker.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetTransactionsByMonthUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    operator fun invoke(year: Int, month: Int): Flow<List<Transaction>> =
        repository.getTransactionsByMonth(year, month)
}

class GetAllTransactionsUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    operator fun invoke(): Flow<List<Transaction>> =
        repository.getAllTransactions()
}

class AddTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    suspend operator fun invoke(transaction: Transaction) =
        repository.insertTransaction(transaction)
}

class UpdateTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    suspend operator fun invoke(transaction: Transaction) =
        repository.updateTransaction(transaction)
}

class DeleteTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    suspend operator fun invoke(transaction: Transaction) =
        repository.deleteTransaction(transaction)
}

class GetMonthlySummaryUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    data class Summary(
        val totalIncome: Double,
        val totalExpense: Double,
        val balance: Double,
        val transactions: List<Transaction>
    )

    operator fun invoke(year: Int, month: Int): Flow<Summary> =
        repository.getTransactionsByMonth(year, month).map { list ->
            val income = list.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
            val expense = list.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
            Summary(
                totalIncome = income,
                totalExpense = expense,
                balance = income - expense,
                transactions = list
            )
        }
}
