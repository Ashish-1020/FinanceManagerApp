package com.ashish.myexpensetracker.data.repository

import com.ashish.myexpensetracker.data.local.dao.TransactionDao
import com.ashish.myexpensetracker.data.local.entity.toDomain
import com.ashish.myexpensetracker.data.local.entity.toEntity
import com.ashish.myexpensetracker.domain.model.Transaction
import com.ashish.myexpensetracker.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

class TransactionRepositoryImpl @Inject constructor(
    private val dao: TransactionDao
) : TransactionRepository {

    override fun getAllTransactions(): Flow<List<Transaction>> =
        dao.getAllTransactions().map { list -> list.map { it.toDomain() } }

    override fun getTransactionsByMonth(year: Int, month: Int): Flow<List<Transaction>> {
        val yearMonth = String.format("%04d-%02d", year, month)
        return dao.getTransactionsByMonth(yearMonth).map { list -> list.map { it.toDomain() } }
    }

    override fun getTransactionsByDateRange(start: LocalDate, end: LocalDate): Flow<List<Transaction>> =
        dao.getTransactionsByDateRange(start.toString(), end.toString())
            .map { list -> list.map { it.toDomain() } }

    override suspend fun insertTransaction(transaction: Transaction) =
        dao.insert(transaction.toEntity())

    override suspend fun updateTransaction(transaction: Transaction) =
        dao.update(transaction.toEntity())

    override suspend fun deleteTransaction(transaction: Transaction) =
        dao.delete(transaction.toEntity())

    override suspend fun getTransactionById(id: Long): Transaction? =
        dao.getById(id)?.toDomain()
}
