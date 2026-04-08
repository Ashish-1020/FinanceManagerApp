package com.ashish.myexpensetracker.domain.model

import java.time.LocalDate

enum class TransactionType { INCOME, EXPENSE }

enum class Category(
    val label: String,
    val emoji: String,
    val colorHex: Long
) {
    FOOD("Food", "🍔", 0xFFFF6B6B),
    TRANSPORT("Transport", "🚗", 0xFF4ECDC4),
    SHOPPING("Shopping", "🛍️", 0xFFFFE66D),
    ENTERTAINMENT("Entertainment", "🎮", 0xFFA8E6CF),
    HEALTH("Health", "💊", 0xFFFF8B94),
    EDUCATION("Education", "📚", 0xFF6C5CE7),
    UTILITIES("Utilities", "💡", 0xFF00B894),
    TRAVEL("Travel", "✈️", 0xFF0984E3),
    SALARY("Salary", "💼", 0xFF00CEC9),
    FREELANCE("Freelance", "💻", 0xFFA29BFE),
    INVESTMENT("Investment", "📈", 0xFF55EFC4),
    OTHER("Other", "💰", 0xFFB2BEC3);
}

data class Transaction(
    val id: Long = 0,
    val title: String,
    val amount: Double,
    val type: TransactionType,
    val category: Category,
    val date: LocalDate,
    val note: String = ""
)
