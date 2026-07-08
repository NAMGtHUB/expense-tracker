package com.nj2407.expensetracker.presentation.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nj2407.expensetracker.presentation.components.BalanceHeroCard
import com.nj2407.expensetracker.presentation.components.EmptyExpenseState
import com.nj2407.expensetracker.presentation.components.ExpenseCard
import com.nj2407.expensetracker.presentation.components.ShimmerExpenseCard
import com.nj2407.expensetracker.presentation.viewmodel.ExpenseUiState
import com.nj2407.expensetracker.presentation.viewmodel.ExpenseViewModel
import com.nj2407.expensetracker.presentation.viewmodel.InsightState
import com.nj2407.expensetracker.presentation.settings.SettingsViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: ExpenseViewModel,
    onNavigateToEdit: (String) -> Unit,
    onNavigateToAdd: () -> Unit
) {
    val state by viewModel.expenseListState.collectAsStateWithLifecycle()
    val operationState by viewModel.operationState.collectAsStateWithLifecycle()
    val insightState by viewModel.insightState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var isRefreshing by remember { mutableStateOf(false) }

    val settingsViewModel: SettingsViewModel = hiltViewModel()
    val monthlyBudget by settingsViewModel.monthlyBudget.collectAsStateWithLifecycle()

    var selectedMonth by remember {
        mutableStateOf(Calendar.getInstance().get(Calendar.MONTH))
    }
    var selectedYear by remember {
        mutableStateOf(Calendar.getInstance().get(Calendar.YEAR))
    }
    var showMonthPicker by remember { mutableStateOf(false) }

    val monthOptions: List<Pair<Int, Int>> = remember {
        buildList {
            val cal = Calendar.getInstance()
            repeat(12) {
                add(Pair(cal.get(Calendar.MONTH), cal.get(Calendar.YEAR)))
                cal.add(Calendar.MONTH, -1)
            }
        }.reversed()
    }

    val filteredExpenses = remember(state.expenses, selectedMonth, selectedYear) {
        state.expenses.filter { expense ->
            val cal = Calendar.getInstance().apply {
                timeInMillis = expense.date
            }
            cal.get(Calendar.MONTH) == selectedMonth &&
                    cal.get(Calendar.YEAR) == selectedYear
        }
    }

    val userId = viewModel.getCurrentUserId()

    // Load expenses once
    LaunchedEffect(userId) {
        if (userId.isNotBlank()) {
            viewModel.loadExpenses(userId)
        }
    }

    // Show snackbar on operation result
    LaunchedEffect(operationState) {
        when (val op = operationState) {
            is ExpenseUiState.Success -> {
                snackbarHostState.showSnackbar(op.message)
                viewModel.clearOperationState()
            }
            is ExpenseUiState.Error -> {
                snackbarHostState.showSnackbar(op.message)
                viewModel.clearOperationState()
            }
            else -> Unit
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.statusBars
    ) { innerPadding ->

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                scope.launch {
                    isRefreshing = true
                    viewModel.loadExpenses(userId)
                    delay(600L)
                    isRefreshing = false
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {

                // ── Greeting Header ──────────────────────────────
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, top = 28.dp, end = 20.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = getGreeting(),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = viewModel.getCurrentUserName(),
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            val currentDate = remember {
                                SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault()).format(Date())
                            }
                            Text(
                                text = currentDate,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Box {
                            OutlinedCard(
                                onClick = { showMonthPicker = true },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp,
                                    MaterialTheme.colorScheme.outline.copy(alpha=0.5f))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = SimpleDateFormat("MMM yyyy", Locale.getDefault())
                                            .format(Calendar.getInstance().apply {
                                                set(Calendar.MONTH, selectedMonth)
                                                set(Calendar.YEAR, selectedYear)
                                            }.time),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        Icons.Filled.KeyboardArrowDown,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = showMonthPicker,
                                onDismissRequest = { showMonthPicker = false }
                            ) {
                                monthOptions.forEach { (month, year) ->
                                    val label = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
                                        .format(Calendar.getInstance().apply {
                                            set(Calendar.MONTH, month)
                                            set(Calendar.YEAR, year)
                                        }.time)
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                label,
                                                color = if (month == selectedMonth && year == selectedYear)
                                                    MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.onSurface
                                            )
                                        },
                                        onClick = {
                                            selectedMonth = month
                                            selectedYear = year
                                            showMonthPicker = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // ── Balance Hero Card ─────────────────────────────
                item {
                    BalanceHeroCard(
                        totalAmount = filteredExpenses.sumOf { it.amount },
                        monthlyBudget = monthlyBudget,
                        expenseCount = filteredExpenses.size,
                        monthLabel = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
                            .format(Calendar.getInstance().apply {
                                set(Calendar.MONTH, selectedMonth)
                                set(Calendar.YEAR, selectedYear)
                            }.time),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }

                // ── Quick Stats Row ───────────────────────────────
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickStatCard(
                            label = "Expenses",
                            value = "${filteredExpenses.size} items",
                            valueColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        QuickStatCard(
                            label = "Highest",
                            value = formatAmountLocal(filteredExpenses.maxOfOrNull { it.amount } ?: 0.0),
                            valueColor = MaterialTheme.colorScheme.error,
                            modifier = Modifier.weight(1f)
                        )
                        QuickStatCard(
                            label = "Categories",
                            value = filteredExpenses.map { it.category }.distinct().size.toString(),
                            valueColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // ── AI Insights ───────────────────────────────────
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    InsightCard(
                        insightState = insightState,
                        onRefresh = {
                            val categoryTotals = filteredExpenses
                                .groupBy { it.category }
                                .mapValues { (_, expenses) ->
                                    expenses.sumOf { it.amount }
                                }
                            viewModel.loadInsights(
                                categoryTotals = categoryTotals,
                                monthlyTotal = filteredExpenses.sumOf { it.amount }
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // ── Recent Expenses Header ─────────────────────────
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent Expenses",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (filteredExpenses.size > 5) {
                            TextButton(onClick = { /* future: see all */ }) {
                                Text("See All")
                            }
                        }
                    }
                }

                // ── Content ───────────────────────────────────────
                if (state.isLoading) {
                    items(3) { ShimmerExpenseCard() }
                } else if (filteredExpenses.isEmpty()) {
                    item {
                        EmptyExpenseState(onAddClick = onNavigateToAdd)
                    }
                } else {
                    val sorted = filteredExpenses.sortedByDescending { it.date }
                    items(
                        items = sorted,
                        key = { it.id }
                    ) { expense ->
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn() + slideInVertically()
                        ) {
                            ExpenseCard(
                                expense = expense,
                                onEdit = {
                                    viewModel.selectExpense(it)
                                    onNavigateToEdit(it.id)
                                },
                                onDelete = {
                                    viewModel.deleteExpense(it)
                                }
                            )
                        }
                    }
                }

                // ── Bottom spacer so FAB doesn't cover last card ──
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
private fun QuickStatCard(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier.height(80.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = valueColor,
                maxLines = 1
            )
        }
    }
}

private fun formatAmountLocal(amount: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    return format.format(amount)
}

fun getGreeting(): String {
    return when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 0..11 -> "Good morning! 👋"
        in 12..16 -> "Good afternoon! 👋"
        else -> "Good evening! 👋"
    }
}
