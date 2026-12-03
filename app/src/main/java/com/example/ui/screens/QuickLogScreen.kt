package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Expense
import com.example.data.model.ExpenseCategory
import com.example.data.model.PaymentMethod
import com.example.data.model.WalletBalance
import com.example.ui.components.BalanceHeroCard
import com.example.ui.components.CalculatorDisplaySection
import com.example.ui.components.CategoryOneTapGrid
import com.example.ui.components.ExpenseItemRow
import com.example.ui.components.FastCalculatorKeypad
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.EmeraldPrimary
import com.example.util.CurrencyFormatter
import java.util.Calendar

@Composable
fun QuickLogScreen(
    wallet: WalletBalance,
    allExpenses: List<Expense>,
    inputExpression: String,
    evaluatedAmount: Double,
    selectedPaymentMethod: PaymentMethod,
    selectedCategory: ExpenseCategory?,
    note: String,
    onPaymentMethodChange: (PaymentMethod) -> Unit,
    onCategoryTap: (ExpenseCategory) -> Unit,
    onDigitClick: (String) -> Unit,
    onOperatorClick: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onAddQuickAmount: (Double) -> Unit,
    onNoteChange: (String) -> Unit,
    onPrimaryLogClick: () -> Unit,
    onAdjustBalanceClick: () -> Unit,
    onDeleteExpense: (Expense) -> Unit,
    modifier: Modifier = Modifier
) {
    // Filter today's expenses
    val todayExpenses = remember(allExpenses) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfToday = cal.timeInMillis
        allExpenses.filter { it.timestamp >= startOfToday }
    }

    val todayTotalSpent = remember(todayExpenses) {
        todayExpenses.sumOf { it.amount }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("quick_log_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))

            // Hero Balance Card with Live Subtraction Preview
            BalanceHeroCard(
                wallet = wallet,
                pendingExpenseAmount = evaluatedAmount,
                activePaymentMethod = selectedPaymentMethod,
                onAdjustBalanceClick = onAdjustBalanceClick
            )
        }

        // Amount Display & Payment Toggle Section
        item {
            CalculatorDisplaySection(
                expression = inputExpression,
                evaluatedAmount = evaluatedAmount,
                selectedPaymentMethod = selectedPaymentMethod,
                onPaymentMethodChange = onPaymentMethodChange,
                note = note,
                onNoteChange = onNoteChange,
                onAddQuickAmount = onAddQuickAmount,
                onClear = onClear
            )
        }

        // Fast Calculator Keypad
        item {
            FastCalculatorKeypad(
                onDigitClick = onDigitClick,
                onOperatorClick = onOperatorClick,
                onBackspace = onBackspace,
                onClear = onClear
            )
        }

        // 1-Tap Category Grid
        item {
            CategoryOneTapGrid(
                selectedCategory = selectedCategory,
                pendingAmount = evaluatedAmount,
                onCategoryTap = onCategoryTap,
                onPrimaryLogClick = onPrimaryLogClick
            )
        }

        // Today's Expense Feed
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Today,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "TODAY'S EXPENSES",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.1.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (todayTotalSpent > 0) {
                    Text(
                        text = "Spent: ${CurrencyFormatter.format(todayTotalSpent)}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CoralExpense
                    )
                }
            }
        }

        if (todayExpenses.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No expenses logged today yet. Key in an amount and tap a category!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(todayExpenses, key = { "today_${it.id}" }) { expense ->
                ExpenseItemRow(
                    expense = expense,
                    onDelete = onDeleteExpense
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
