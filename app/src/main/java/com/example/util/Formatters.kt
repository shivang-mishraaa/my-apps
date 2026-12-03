package com.example.util

import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object CurrencyFormatter {
    private val standardFormat = DecimalFormat("##,##,##0.##")
    private val integerFormat = DecimalFormat("##,##,##0")

    fun format(amount: Double, symbol: String = "₹"): String {
        val isWhole = amount % 1.0 == 0.0
        val formatted = if (isWhole) integerFormat.format(amount) else standardFormat.format(amount)
        return "$symbol$formatted"
    }

    fun formatWithSign(amount: Double, symbol: String = "₹"): String {
        return if (amount < 0) {
            "-$symbol${standardFormat.format(-amount)}"
        } else {
            "$symbol${standardFormat.format(amount)}"
        }
    }
}

object DateUtils {
    private val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
    private val dayFormat = SimpleDateFormat("EEE, dd MMM", Locale.getDefault())
    private val monthYearFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())

    fun formatTime(timestamp: Long): String {
        return timeFormat.format(Date(timestamp))
    }

    fun formatDateGroup(timestamp: Long): String {
        val now = Calendar.getInstance()
        val itemCal = Calendar.getInstance().apply { timeInMillis = timestamp }

        return when {
            isSameDay(now, itemCal) -> "Today"
            isYesterday(now, itemCal) -> "Yesterday"
            else -> dayFormat.format(Date(timestamp))
        }
    }

    fun formatMonthYear(year: Int, month: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return monthYearFormat.format(cal.time)
    }

    private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    private fun isYesterday(today: Calendar, other: Calendar): Boolean {
        val yesterday = (today.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, -1)
        }
        return isSameDay(yesterday, other)
    }
}
