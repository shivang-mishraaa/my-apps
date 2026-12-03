package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Expense
import com.example.data.model.WalletBalance
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY timestamp DESC")
    fun getAllExpenses(): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE timestamp >= :startTime AND timestamp <= :endTime ORDER BY timestamp DESC")
    fun getExpensesInRange(startTime: Long, endTime: Long): Flow<List<Expense>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense): Long

    @Delete
    suspend fun deleteExpense(expense: Expense)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteExpenseById(id: Long)

    @Update
    suspend fun updateExpense(expense: Expense)
}

@Dao
interface WalletDao {
    @Query("SELECT * FROM wallet_balance WHERE id = 1 LIMIT 1")
    fun getWalletBalance(): Flow<WalletBalance?>

    @Query("SELECT * FROM wallet_balance WHERE id = 1 LIMIT 1")
    suspend fun getWalletBalanceOnce(): WalletBalance?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setWalletBalance(balance: WalletBalance)
}
