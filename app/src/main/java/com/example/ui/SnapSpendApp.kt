package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.BalanceAdjustSheet
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.MonthlyReportScreen
import com.example.ui.screens.QuickLogScreen
import com.example.ui.theme.EmeraldPrimary
import kotlinx.coroutines.flow.collectLatest

enum class MainNavTab(val label: String) {
    QUICK_LOG("Quick Log"),
    ANALYTICS("Analytics"),
    MONTHLY_REPORT("Report")
}

@Composable
fun SnapSpendApp(
    viewModel: MainViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(MainNavTab.QUICK_LOG) }
    var showAdjustBalanceSheet by remember { mutableStateOf(false) }

    val wallet by viewModel.walletBalance.collectAsStateWithLifecycle()
    val allExpenses by viewModel.allExpenses.collectAsStateWithLifecycle()
    val inputExpression by viewModel.inputExpression.collectAsStateWithLifecycle()
    val evaluatedAmount by viewModel.evaluatedAmount.collectAsStateWithLifecycle()
    val selectedPaymentMethod by viewModel.selectedPaymentMethod.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val quickNote by viewModel.quickNote.collectAsStateWithLifecycle()
    val analyticsRange by viewModel.analyticsRange.collectAsStateWithLifecycle()
    val reportYear by viewModel.reportYear.collectAsStateWithLifecycle()
    val reportMonth by viewModel.reportMonth.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    // Listen to ViewModel events (e.g. snackbar)
    LaunchedEffect(Unit) {
        viewModel.eventFlow.collectLatest { message ->
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = if (message.startsWith("Logged")) "Undo" else null,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undoLastExpense()
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .testTag("main_navigation_bar")
            ) {
                // Tab 1: Quick Log & Calculator
                NavigationBarItem(
                    selected = selectedTab == MainNavTab.QUICK_LOG,
                    onClick = { selectedTab = MainNavTab.QUICK_LOG },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == MainNavTab.QUICK_LOG) Icons.Filled.FlashOn else Icons.Outlined.FlashOn,
                            contentDescription = "Quick Log"
                        )
                    },
                    label = {
                        Text(
                            text = "Quick Log",
                            fontWeight = if (selectedTab == MainNavTab.QUICK_LOG) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = EmeraldPrimary.copy(alpha = 0.2f),
                        selectedIconColor = EmeraldPrimary,
                        selectedTextColor = EmeraldPrimary
                    ),
                    modifier = Modifier.testTag("nav_tab_quick_log")
                )

                // Tab 2: Analytics & Trends
                NavigationBarItem(
                    selected = selectedTab == MainNavTab.ANALYTICS,
                    onClick = { selectedTab = MainNavTab.ANALYTICS },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == MainNavTab.ANALYTICS) Icons.Filled.Assessment else Icons.Outlined.Assessment,
                            contentDescription = "Analytics"
                        )
                    },
                    label = {
                        Text(
                            text = "Analytics",
                            fontWeight = if (selectedTab == MainNavTab.ANALYTICS) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = EmeraldPrimary.copy(alpha = 0.2f),
                        selectedIconColor = EmeraldPrimary,
                        selectedTextColor = EmeraldPrimary
                    ),
                    modifier = Modifier.testTag("nav_tab_analytics")
                )

                // Tab 3: Monthly Report
                NavigationBarItem(
                    selected = selectedTab == MainNavTab.MONTHLY_REPORT,
                    onClick = { selectedTab = MainNavTab.MONTHLY_REPORT },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == MainNavTab.MONTHLY_REPORT) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarMonth,
                            contentDescription = "Monthly Report"
                        )
                    },
                    label = {
                        Text(
                            text = "Monthly Report",
                            fontWeight = if (selectedTab == MainNavTab.MONTHLY_REPORT) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = EmeraldPrimary.copy(alpha = 0.2f),
                        selectedIconColor = EmeraldPrimary,
                        selectedTextColor = EmeraldPrimary
                    ),
                    modifier = Modifier.testTag("nav_tab_report")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(
                targetState = selectedTab,
                label = "screen_crossfade"
            ) { tab ->
                when (tab) {
                    MainNavTab.QUICK_LOG -> {
                        QuickLogScreen(
                            wallet = wallet,
                            allExpenses = allExpenses,
                            inputExpression = inputExpression,
                            evaluatedAmount = evaluatedAmount,
                            selectedPaymentMethod = selectedPaymentMethod,
                            selectedCategory = selectedCategory,
                            note = quickNote,
                            onPaymentMethodChange = viewModel::selectPaymentMethod,
                            onCategoryTap = viewModel::onOneTapLog,
                            onDigitClick = viewModel::onDigitClick,
                            onOperatorClick = viewModel::onOperatorClick,
                            onBackspace = viewModel::onBackspace,
                            onClear = viewModel::onClear,
                            onAddQuickAmount = viewModel::onAddQuickAmount,
                            onNoteChange = viewModel::setNote,
                            onPrimaryLogClick = viewModel::onLogCurrentExpense,
                            onAdjustBalanceClick = { showAdjustBalanceSheet = true },
                            onDeleteExpense = viewModel::deleteExpense
                        )
                    }

                    MainNavTab.ANALYTICS -> {
                        AnalyticsScreen(
                            expenses = allExpenses,
                            selectedRange = analyticsRange,
                            onSelectRange = viewModel::setAnalyticsRange
                        )
                    }

                    MainNavTab.MONTHLY_REPORT -> {
                        MonthlyReportScreen(
                            expenses = allExpenses,
                            selectedYear = reportYear,
                            selectedMonth = reportMonth,
                            onNavigateMonth = viewModel::navigateReportMonth,
                            onDeleteExpense = viewModel::deleteExpense
                        )
                    }
                }
            }
        }

        // Balance Adjust Bottom Sheet
        if (showAdjustBalanceSheet) {
            BalanceAdjustSheet(
                wallet = wallet,
                onDismiss = { showAdjustBalanceSheet = false },
                onSaveTotalBalances = viewModel::setWalletBalances,
                onAddFunds = viewModel::addFunds
            )
        }
    }
}
