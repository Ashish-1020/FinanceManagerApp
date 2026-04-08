package com.ashish.myexpensetracker.ui.components.currencychoser

data class Currency(
    val code: String,
    val name: String,
    val flagEmoji: String,
    val isFavorite: Boolean = false,
    val isEnabled: Boolean = false
)