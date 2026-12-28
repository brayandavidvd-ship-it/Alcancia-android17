package com.example.ui.components

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

object CurrencyUtils {
    fun formatAmount(amount: Double, symbol: String = "$"): String {
        val normalized = if (abs(amount) < 0.005) 0.0 else amount
        val prefix = if (normalized < 0.0) "-" else ""
        val formatter = NumberFormat.getNumberInstance(Locale.getDefault()).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        val formattedNumber = formatter.format(abs(normalized))
        return "$prefix$symbol$formattedNumber"
    }

    fun formatCompact(amount: Double, symbol: String = "$"): String {
        val normalized = if (abs(amount) < 0.005) 0.0 else amount
        val prefix = if (normalized < 0.0) "-" else ""
        val formatter = NumberFormat.getNumberInstance(Locale.getDefault()).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 2
        }
        return "$prefix$symbol${formatter.format(abs(normalized))}"
    }
}
