package com.example.finfam.utils

import java.text.NumberFormat
import java.util.Locale

object FormatUtils {
    fun formatCurrency(amount: Double): String {
        val format = NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN"))
        format.minimumFractionDigits = if (amount % 1.0 == 0.0) 0 else 2
        format.maximumFractionDigits = 2
        return "₹${format.format(amount)}"
    }
}
