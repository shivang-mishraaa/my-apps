package com.example.ui.screens

import android.content.Context
import android.content.Intent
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.NorthEast
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Expense
import com.example.data.model.ExpenseCategory
import com.example.data.model.PaymentMethod
import com.example.ui.CategoryStat
import com.example.ui.components.CategoryIcon
import com.example.ui.components.ExpenseItemRow
import com.example.ui.theme.CashBrandColor
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.UpiBrandColor
import com.example.util.CurrencyFormatter
import com.example.util.DateUtils
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun MonthlyReportScreen(
    expenses: List<Expense>,
    selectedYear: Int,
    selectedMonth: Int,
    onNavigateMonth: (Int) -> Unit,
    onDeleteExpense: (Expense) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Filter expenses for selected month & year
    val monthExpenses = remember(expenses, selectedYear, selectedMonth) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, selectedYear)
            set(Calendar.MONTH, selectedMonth - 1)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startMs = cal.timeInMillis

        val endCal = (cal.clone() as Calendar).apply {
            add(Calendar.MONTH, 1)
        }
        val endMs = endCal.timeInMillis

        expenses.filter { it.timestamp in startMs until endMs }
    }

    val totalMonthSpent = remember(monthExpenses) { monthExpenses.sumOf { it.amount } }

    val upiMonthSpent = remember(monthExpenses) {
        monthExpenses.filter { it.paymentMethod == PaymentMethod.UPI }.sumOf { it.amount }
    }
    val cashMonthSpent = remember(monthExpenses) {
        monthExpenses.filter { it.paymentMethod == PaymentMethod.CASH }.sumOf { it.amount }
    }

    val daysInMonth = remember(selectedYear, selectedMonth) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, selectedYear)
            set(Calendar.MONTH, selectedMonth - 1)
        }
        cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    val dailyAverage = if (daysInMonth > 0) totalMonthSpent / daysInMonth else 0.0

    // Top Category
    val categoryStats = remember(monthExpenses, totalMonthSpent) {
        val grouped = monthExpenses.groupBy { it.category }
        grouped.map { (cat, list) ->
            val sum = list.sumOf { it.amount }
            val pct = if (totalMonthSpent > 0) ((sum / totalMonthSpent) * 100).toFloat() else 0f
            CategoryStat(cat, sum, list.size, pct)
        }.sortedByDescending { it.totalAmount }
    }

    val topCategoryStat = categoryStats.firstOrNull()

    // Highest Day Spend
    val highestDayInfo = remember(monthExpenses) {
        val dayFormat = SimpleDateFormat("dd MMM (EEE)", Locale.getDefault())
        val dayCal = Calendar.getInstance()
        val dayGrouped = monthExpenses.groupBy { exp ->
            dayCal.timeInMillis = exp.timestamp
            dayCal.get(Calendar.DAY_OF_MONTH)
        }
        var maxDayNumber = -1
        var maxAmount = 0.0
        var maxTimestamp = 0L

        dayGrouped.forEach { (day, list) ->
            val sum = list.sumOf { it.amount }
            if (sum > maxAmount) {
                maxAmount = sum
                maxDayNumber = day
                maxTimestamp = list.first().timestamp
            }
        }

        if (maxDayNumber > 0) {
            Pair(dayFormat.format(Date(maxTimestamp)), maxAmount)
        } else null
    }

    // Group expenses by Date for chronological review
    val groupedExpenses = remember(monthExpenses) {
        monthExpenses.groupBy { exp -> DateUtils.formatDateGroup(exp.timestamp) }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("monthly_report_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))

            // Month Navigator Header
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onNavigateMonth(-1) },
                        modifier = Modifier.testTag("prev_month_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Previous Month",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = DateUtils.formatMonthYear(selectedYear, selectedMonth),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(
                        onClick = { onNavigateMonth(1) },
                        modifier = Modifier.testTag("next_month_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Next Month",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Hero Monthly Summary Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                )
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "MONTHLY EXPENSE SUMMARY",
                            style = MaterialTheme.typography.labelMedium.copy(
                                letterSpacing = 1.2.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Share Report Pill Button
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    shareMonthlySummary(
                                        context = context,
                                        monthName = DateUtils.formatMonthYear(selectedYear, selectedMonth),
                                        totalSpent = totalMonthSpent,
                                        upiSpent = upiMonthSpent,
                                        cashSpent = cashMonthSpent,
                                        dailyAvg = dailyAverage,
                                        topCategory = topCategoryStat,
                                        stats = categoryStats
                                    )
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("share_summary_button"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share Report",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Share",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = CurrencyFormatter.format(totalMonthSpent),
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp
                        ),
                        color = CoralExpense
                    )

                    Text(
                        text = "${monthExpenses.size} total transactions logged this month",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // 2x2 Metric Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ReportMetricItem(
                            title = "Daily Average",
                            value = CurrencyFormatter.format(dailyAverage),
                            icon = Icons.Default.ShowChart,
                            color = EmeraldPrimary,
                            modifier = Modifier.weight(1f)
                        )

                        ReportMetricItem(
                            title = "Top Category",
                            value = topCategoryStat?.category?.displayName ?: "None",
                            subtitle = if (topCategoryStat != null) CurrencyFormatter.format(topCategoryStat.totalAmount) else "",
                            icon = Icons.Default.Star,
                            color = topCategoryStat?.category?.color ?: EmeraldPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ReportMetricItem(
                            title = "UPI Spent",
                            value = CurrencyFormatter.format(upiMonthSpent),
                            icon = Icons.Default.PhoneAndroid,
                            color = UpiBrandColor,
                            modifier = Modifier.weight(1f)
                        )

                        ReportMetricItem(
                            title = "Cash Spent",
                            value = CurrencyFormatter.format(cashMonthSpent),
                            icon = Icons.Default.Payments,
                            color = CashBrandColor,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (highestDayInfo != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Peak Spending Day:",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${highestDayInfo.first}: ${CurrencyFormatter.format(highestDayInfo.second)}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = CoralExpense
                                )
                            }
                        }
                    }
                }
            }
        }

        // Categorized Breakdown
        if (categoryStats.isNotEmpty()) {
            item {
                Text(
                    text = "Category Breakdown",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            items(categoryStats, key = { "rep_${it.category.id}" }) { stat ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(stat.category.color.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CategoryIcon(
                                        category = stat.category,
                                        tint = stat.category.color,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = stat.category.displayName,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${stat.count} items • ${"%.1f".format(stat.percentage)}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Text(
                                text = CurrencyFormatter.format(stat.totalAmount),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        LinearProgressIndicator(
                            progress = { stat.percentage / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = stat.category.color,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }
        }

        // Transactions grouped by Date
        if (groupedExpenses.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Transaction History",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            groupedExpenses.forEach { (dateHeader, exps) ->
                val daySubtotal = exps.sumOf { it.amount }
                item(key = "header_$dateHeader") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = dateHeader,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "-${CurrencyFormatter.format(daySubtotal)}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = CoralExpense
                        )
                    }
                }

                items(exps, key = { "item_${it.id}" }) { expense ->
                    ExpenseItemRow(
                        expense = expense,
                        onDelete = onDeleteExpense
                    )
                }
            }
        } else {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No expenses logged for this month",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap on 'Quick Log' to start tracking",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ReportMetricItem(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    subtitle: String = ""
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                RoundedCornerShape(16.dp)
            )
            .padding(12.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )

            if (subtitle.isNotEmpty()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = color,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

private fun shareMonthlySummary(
    context: Context,
    monthName: String,
    totalSpent: Double,
    upiSpent: Double,
    cashSpent: Double,
    dailyAvg: Double,
    topCategory: CategoryStat?,
    stats: List<CategoryStat>
) {
    val sb = StringBuilder()
    sb.appendLine("📊 FinTrack Monthly Report: $monthName")
    sb.appendLine("━━━━━━━━━━━━━━━━━━━━━")
    sb.appendLine("💰 Total Spent: ${CurrencyFormatter.format(totalSpent)}")
    sb.appendLine("📈 Daily Average: ${CurrencyFormatter.format(dailyAvg)}")
    sb.appendLine("📱 UPI / Online: ${CurrencyFormatter.format(upiSpent)}")
    sb.appendLine("💵 Cash: ${CurrencyFormatter.format(cashSpent)}")
    if (topCategory != null) {
        sb.appendLine("⭐ Top Category: ${topCategory.category.displayName} (${CurrencyFormatter.format(topCategory.totalAmount)})")
    }
    sb.appendLine("━━━━━━━━━━━━━━━━━━━━━")
    sb.appendLine("📁 Category Breakdown:")
    stats.forEach { stat ->
        sb.appendLine(" • ${stat.category.displayName}: ${CurrencyFormatter.format(stat.totalAmount)} (${"%.1f".format(stat.percentage)}%)")
    }
    sb.appendLine("━━━━━━━━━━━━━━━━━━━━━")
    sb.appendLine("Generated via FinTrack")

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "FinTrack Monthly Report - $monthName")
        putExtra(Intent.EXTRA_TEXT, sb.toString())
    }
    context.startActivity(Intent.createChooser(intent, "Share Monthly Summary"))
}
