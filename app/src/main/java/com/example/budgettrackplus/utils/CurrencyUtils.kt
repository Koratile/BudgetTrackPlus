package com.example.budgettrackplus.utils

import java.text.NumberFormat
import java.util.*

object CurrencyUtils {

    private val currencyFormat: NumberFormat = NumberFormat.getCurrencyInstance(Locale("en", "ZA")).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }

    fun format(amount: Double): String {
        return currencyFormat.format(amount)
    }

    fun formatWithoutSymbol(amount: Double): String {
        return String.format("%.2f", amount)
    }

    fun parse(input: String): Double? {
        return try {
            input.replace("R", "")
                .replace(",", "")
                .trim()
                .toDoubleOrNull()
        } catch (e: Exception) {
            null
        }
    }
}