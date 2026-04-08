package com.ashish.myexpensetracker.ui.components.currencychoser

private val inrPerUnitRates = mapOf(
    "INR" to 1.0,
    "USD" to 91.0,
    "EUR" to 98.0,
    "GBP" to 114.0,
    "CAD" to 67.0,
    "AUD" to 60.0,
    "JPY" to 0.62,
    "SGD" to 68.0
)

fun inrPerUnit(code: String): Double = inrPerUnitRates[code] ?: 1.0

fun convertFromInr(amountInInr: Double, targetCurrencyCode: String): Double {
    val rate = inrPerUnit(targetCurrencyCode)
    return amountInInr / rate
}

fun currencySymbol(code: String): String = when (code) {
    "INR" -> "₹"
    "USD" -> "$"
    "EUR" -> "€"
    "GBP" -> "£"
    "JPY" -> "¥"
    "SGD" -> "S$"
    "CAD" -> "C$"
    "AUD" -> "A$"
    else -> code
}

fun currencyDisplayName(code: String): String = when (code) {
    "INR" -> "Indian Rupee"
    "USD" -> "US Dollar"
    "EUR" -> "Euro"
    "GBP" -> "British Pound"
    "CAD" -> "Canadian Dollar"
    "AUD" -> "Australian Dollar"
    "JPY" -> "Japanese Yen"
    "SGD" -> "Singapore Dollar"
    else -> code
}
