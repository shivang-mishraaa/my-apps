package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class PaymentMethod(val label: String, val shortLabel: String) {
    UPI("UPI / Online", "UPI"),
    CASH("Cash in Hand", "Cash")
}

enum class ExpenseCategory(
    val id: String,
    val displayName: String,
    val iconKey: String,
    val colorHex: Long
) {
    FOOD("food", "Food & Meals", "food", 0xFFF97316),
    GROCERIES("groceries", "Groceries", "groceries", 0xFF10B981),
    CHAI_SNACKS("chai_snacks", "Chai & Snacks", "chai", 0xFFF59E0B),
    TRAVEL("travel", "Travel & Fuel", "travel", 0xFF06B6D4),
    SHOPPING("shopping", "Shopping", "shopping", 0xFF8B5CF6),
    BILLS("bills", "Bills & Recharge", "bills", 0xFFEAB308),
    HEALTH("health", "Health & Meds", "health", 0xFFEF4444),
    ENTERTAINMENT("entertainment", "Entertainment", "entertainment", 0xFFEC4899),
    OTHERS("others", "Others", "others", 0xFF64748B);

    val color: Color get() = Color(colorHex)
}
