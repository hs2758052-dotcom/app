
package com.example.buildingmanager.utils

import java.text.NumberFormat
import java.util.Locale

object PersianNumberFormatter {
    
    private val farsiDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    private val englishDigits = charArrayOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9')

    fun toPersianDigits(number: String): String {
        val result = StringBuilder()
        for (ch in number) {
            val index = englishDigits.indexOf(ch)
            result.append(if (index != -1) farsiDigits[index] else ch)
        }
        return result.toString()
    }

    fun formatCurrency(amount: Int): String {
        val formatter = NumberFormat.getIntegerInstance(Locale("fa", "IR"))
        // Note: NumberFormat might add currency symbol, we want custom
        // Simple replacement for 3-digit separator
        val formatted = String.format("%,d", amount).replace(",", "،")
        return "$formatted تومان"
    }
}
