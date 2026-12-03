package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.Expense
import com.example.data.model.ExpenseCategory
import com.example.data.model.PaymentMethod
import com.example.data.model.WalletBalance
import com.example.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

enum class TimeRange(val label: String) {
    TODAY("Today"),
    THIS_WEEK("This Week"),
    THIS_MONTH("This Month"),
    ALL("All Time")
}

data class CategoryStat(
    val category: ExpenseCategory,
    val totalAmount: Double,
    val count: Int,
    val percentage: Float
)

data class DaySpendStat(
    val dayLabel: String,
    val amount: Double,
    val dateMillis: Long
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val repository = ExpenseRepository(database.expenseDao(), database.walletDao())

    val walletBalance: StateFlow<WalletBalance> = repository.walletBalance
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = WalletBalance()
        )

    val allExpenses: StateFlow<List<Expense>> = repository.allExpenses
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Calculator & Instant Logging State
    private val _inputExpression = MutableStateFlow("")
    val inputExpression: StateFlow<String> = _inputExpression.asStateFlow()

    private val _selectedPaymentMethod = MutableStateFlow(PaymentMethod.UPI)
    val selectedPaymentMethod: StateFlow<PaymentMethod> = _selectedPaymentMethod.asStateFlow()

    private val _selectedCategory = MutableStateFlow<ExpenseCategory?>(ExpenseCategory.FOOD)
    val selectedCategory: StateFlow<ExpenseCategory?> = _selectedCategory.asStateFlow()

    private val _quickNote = MutableStateFlow("")
    val quickNote: StateFlow<String> = _quickNote.asStateFlow()

    // Analytics Range
    private val _analyticsRange = MutableStateFlow(TimeRange.THIS_MONTH)
    val analyticsRange: StateFlow<TimeRange> = _analyticsRange.asStateFlow()

    // Monthly Report Selection (Year, Month: 1-12)
    private val initialCal = Calendar.getInstance()
    private val _reportYear = MutableStateFlow(initialCal.get(Calendar.YEAR))
    val reportYear: StateFlow<Int> = _reportYear.asStateFlow()

    private val _reportMonth = MutableStateFlow(initialCal.get(Calendar.MONTH) + 1)
    val reportMonth: StateFlow<Int> = _reportMonth.asStateFlow()

    // One-time UI events (e.g. snackbar message)
    private val _eventFlow = MutableSharedFlow<String>()
    val eventFlow = _eventFlow.asSharedFlow()

    // Last logged expense for instant undo
    private val _lastLoggedExpense = MutableStateFlow<Expense?>(null)
    val lastLoggedExpense: StateFlow<Expense?> = _lastLoggedExpense.asStateFlow()

    // Evaluated amount from the input expression
    val evaluatedAmount: StateFlow<Double> = _inputExpression
        .combine(_selectedPaymentMethod) { expr, _ -> evaluateExpression(expr) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.0
        )

    fun onDigitClick(digit: String) {
        val current = _inputExpression.value
        if (digit == ".") {
            // Avoid multiple dots in current token
            val lastToken = current.split("+", "-").lastOrNull() ?: ""
            if (lastToken.contains(".")) return
            if (lastToken.isEmpty()) {
                _inputExpression.value = current + "0."
                return
            }
        }
        if (current == "0" && digit != ".") {
            _inputExpression.value = digit
        } else {
            _inputExpression.value = current + digit
        }
    }

    fun onOperatorClick(op: String) {
        val current = _inputExpression.value.trim()
        if (current.isEmpty()) return
        if (current.endsWith("+") || current.endsWith("-") || current.endsWith(".")) {
            _inputExpression.value = current.dropLast(1) + op
        } else {
            _inputExpression.value = "$current $op "
        }
    }

    fun onBackspace() {
        val current = _inputExpression.value
        if (current.isNotEmpty()) {
            _inputExpression.value = current.trimEnd().dropLast(1).trimEnd()
        }
    }

    fun onClear() {
        _inputExpression.value = ""
        _quickNote.value = ""
    }

    fun onAddQuickAmount(addAmount: Double) {
        val currentVal = evaluateExpression(_inputExpression.value)
        val newVal = currentVal + addAmount
        val isWhole = newVal % 1.0 == 0.0
        _inputExpression.value = if (isWhole) newVal.toLong().toString() else "%.2f".format(newVal)
    }

    fun setQuickAmountDirect(amount: Double) {
        val isWhole = amount % 1.0 == 0.0
        _inputExpression.value = if (isWhole) amount.toLong().toString() else "%.2f".format(amount)
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        _selectedPaymentMethod.value = method
    }

    fun selectCategory(category: ExpenseCategory) {
        _selectedCategory.value = category
    }

    fun setNote(note: String) {
        _quickNote.value = note
    }

    fun setAnalyticsRange(range: TimeRange) {
        _analyticsRange.value = range
    }

    fun setReportMonth(year: Int, month: Int) {
        _reportYear.value = year
        _reportMonth.value = month
    }

    fun navigateReportMonth(delta: Int) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, _reportYear.value)
            set(Calendar.MONTH, _reportMonth.value - 1)
            add(Calendar.MONTH, delta)
        }
        _reportYear.value = cal.get(Calendar.YEAR)
        _reportMonth.value = cal.get(Calendar.MONTH) + 1
    }

    // 1-Tap Log: Tapping a category button directly logs the entered amount!
    fun onOneTapLog(category: ExpenseCategory) {
        val amount = evaluateExpression(_inputExpression.value)
        if (amount <= 0.0) {
            viewModelScope.launch {
                _eventFlow.emit("Please enter an expense amount first")
            }
            return
        }

        viewModelScope.launch {
            val logged = repository.logExpense(
                amount = amount,
                category = category,
                paymentMethod = _selectedPaymentMethod.value,
                note = _quickNote.value
            )
            _lastLoggedExpense.value = logged
            _inputExpression.value = ""
            _quickNote.value = ""
            _eventFlow.emit("Logged ₹${"%.0f".format(amount)} under ${category.displayName}")
        }
    }

    // Standard Log button
    fun onLogCurrentExpense() {
        val cat = _selectedCategory.value ?: ExpenseCategory.OTHERS
        onOneTapLog(cat)
    }

    fun undoLastExpense() {
        val last = _lastLoggedExpense.value ?: return
        viewModelScope.launch {
            repository.deleteExpense(last)
            _lastLoggedExpense.value = null
            _eventFlow.emit("Restored ₹${"%.0f".format(last.amount)} to balance")
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
            _eventFlow.emit("Deleted expense of ₹${"%.0f".format(expense.amount)}")
        }
    }

    fun setWalletBalances(cash: Double, upi: Double) {
        viewModelScope.launch {
            repository.setTotalBalances(cash, upi)
            _eventFlow.emit("Total balance updated successfully")
        }
    }

    fun addFunds(cashDelta: Double, upiDelta: Double) {
        viewModelScope.launch {
            repository.addFunds(cashDelta, upiDelta)
            _eventFlow.emit("Added funds to balance")
        }
    }

    private fun evaluateExpression(expr: String): Double {
        if (expr.isBlank()) return 0.0
        val sanitized = expr.replace(" ", "")
        return try {
            // Split tokens by '+' and evaluate
            val plusTokens = sanitized.split("+")
            var total = 0.0
            for (token in plusTokens) {
                if (token.contains("-")) {
                    val minusTokens = token.split("-")
                    val first = minusTokens.firstOrNull()?.toDoubleOrNull() ?: 0.0
                    val sub = minusTokens.drop(1).mapNotNull { it.toDoubleOrNull() }.sum()
                    total += (first - sub)
                } else {
                    total += (token.toDoubleOrNull() ?: 0.0)
                }
            }
            total
        } catch (_: Exception) {
            0.0
        }
    }
}
