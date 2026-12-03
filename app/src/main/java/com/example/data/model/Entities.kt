package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val category: ExpenseCategory,
    val paymentMethod: PaymentMethod,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "wallet_balance")
data class WalletBalance(
    @PrimaryKey
    val id: Int = 1,
    val cashBalance: Double = 0.0,
    val upiBalance: Double = 0.0,
    val initialCashSet: Double = 0.0,
    val initialUpiSet: Double = 0.0,
    val lastUpdated: Long = System.currentTimeMillis()
) {
    val totalBalance: Double get() = cashBalance + upiBalance
}
