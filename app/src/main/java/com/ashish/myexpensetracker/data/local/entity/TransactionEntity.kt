package com.ashish.myexpensetracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ashish.myexpensetracker.domain.model.Category
import com.ashish.myexpensetracker.domain.model.Transaction
import com.ashish.myexpensetracker.domain.model.TransactionType
import java.time.LocalDate

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val type: String,        // TransactionType.name
    val category: String,   // Category.name
    val date: String,       // LocalDate.toString() ISO-8601
    val note: String = ""
)

fun TransactionEntity.toDomain() = Transaction(
    id = id,
    title = title,
    amount = amount,
    type = TransactionType.valueOf(type),
    category = Category.valueOf(category),
    date = LocalDate.parse(date),
    note = note
)

fun Transaction.toEntity() = TransactionEntity(
    id = id,
    title = title,
    amount = amount,
    type = type.name,
    category = category.name,
    date = date.toString(),
    note = note
)
