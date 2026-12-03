package com.example.data.repository

import com.example.data.dao.ExpenseDao
import com.example.data.dao.WalletDao
import com.example.data.model.Expense
import com.example.data.model.ExpenseCategory
import com.example.data.model.PaymentMethod
import com.example.data.model.WalletBalance
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ExpenseRepository(
    private val expenseDao: ExpenseDao,
    private val walletDao: WalletDao
) {
    val allExpenses: Flow<List<Expense>> = expenseDao.getAllExpenses()

    val walletBalance: Flow<WalletBalance> = walletDao.getWalletBalance().map { balance ->
        balance ?: WalletBalance(id = 1, cashBalance = 0.0, upiBalance = 0.0)
    }

    suspend fun logExpense(
        amount: Double,
        category: ExpenseCategory,
        paymentMethod: PaymentMethod,
        note: String
    ): Expense {
        val currentWallet = walletDao.getWalletBalanceOnce() ?: WalletBalance(id = 1, cashBalance = 0.0, upiBalance = 0.0)
        
        val updatedCash = if (paymentMethod == PaymentMethod.CASH) currentWallet.cashBalance - amount else currentWallet.cashBalance
        val updatedUpi = if (paymentMethod == PaymentMethod.UPI) currentWallet.upiBalance - amount else currentWallet.upiBalance
        
        walletDao.setWalletBalance(
            currentWallet.copy(
                cashBalance = updatedCash,
                upiBalance = updatedUpi,
                lastUpdated = System.currentTimeMillis()
            )
        )

        val newExpense = Expense(
            amount = amount,
            category = category,
            paymentMethod = paymentMethod,
            note = note.trim(),
            timestamp = System.currentTimeMillis()
        )
        val insertedId = expenseDao.insertExpense(newExpense)
        return newExpense.copy(id = insertedId)
    }

    suspend fun deleteExpense(expense: Expense) {
        val currentWallet = walletDao.getWalletBalanceOnce() ?: WalletBalance(id = 1, cashBalance = 0.0, upiBalance = 0.0)

        // Refund the amount back to the corresponding balance
        val restoredCash = if (expense.paymentMethod == PaymentMethod.CASH) currentWallet.cashBalance + expense.amount else currentWallet.cashBalance
        val restoredUpi = if (expense.paymentMethod == PaymentMethod.UPI) currentWallet.upiBalance + expense.amount else currentWallet.upiBalance

        walletDao.setWalletBalance(
            currentWallet.copy(
                cashBalance = restoredCash,
                upiBalance = restoredUpi,
                lastUpdated = System.currentTimeMillis()
            )
        )

        expenseDao.deleteExpense(expense)
    }

    suspend fun setTotalBalances(cash: Double, upi: Double) {
        val currentWallet = walletDao.getWalletBalanceOnce() ?: WalletBalance(id = 1, cashBalance = 0.0, upiBalance = 0.0)
        walletDao.setWalletBalance(
            currentWallet.copy(
                cashBalance = cash,
                upiBalance = upi,
                initialCashSet = cash,
                initialUpiSet = upi,
                lastUpdated = System.currentTimeMillis()
            )
        )
    }

    suspend fun addFunds(cashDelta: Double, upiDelta: Double) {
        val currentWallet = walletDao.getWalletBalanceOnce() ?: WalletBalance(id = 1, cashBalance = 0.0, upiBalance = 0.0)
        walletDao.setWalletBalance(
            currentWallet.copy(
                cashBalance = currentWallet.cashBalance + cashDelta,
                upiBalance = currentWallet.upiBalance + upiDelta,
                lastUpdated = System.currentTimeMillis()
            )
        )
    }

    fun getExpensesInRange(startTime: Long, endTime: Long): Flow<List<Expense>> {
        return expenseDao.getExpensesInRange(startTime, endTime)
    }
}
