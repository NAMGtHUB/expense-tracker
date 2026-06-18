package com.nj2407.expensetracker.presentation.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.firebase.auth.FirebaseAuth
import com.nj2407.expensetracker.presentation.components.EmptyExpenseState
import com.nj2407.expensetracker.presentation.components.ExpenseCard
import com.nj2407.expensetracker.presentation.components.ShimmerExpenseCard
import com.nj2407.expensetracker.presentation.components.ShimmerSummaryCard
import com.nj2407.expensetracker.presentation.components.SummaryCardsRow
import com.nj2407.expensetracker.presentation.viewmodel.ExpenseUiState
import com.nj2407.expensetracker.presentation.viewmodel.ExpenseViewModel
import com.nj2407.expensetracker.presentation.viewmodel.InsightState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar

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
    val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val scope = rememberCoroutineScope()
    var isRefreshing by remember { mutableStateOf(false) }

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

                // ── Greeting ──────────────────────────────────────
                item {
                    Text(
                        text = getGreeting(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(
                            start = 16.dp, end = 16.dp, top = 24.dp
                        )
                    )
                    Text(
                        text = "Here's your spending summary",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(
                            horizontal = 16.dp, vertical = 4.dp
                        )
                    )
                }

                // ── Summary Cards ─────────────────────────────────
                item {
                    if (state.isLoading) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 16.dp)
                        ) {
                            ShimmerSummaryCard(modifier = Modifier.weight(1f))
                            Spacer(modifier = Modifier.padding(horizontal = 6.dp))
                            ShimmerSummaryCard(modifier = Modifier.weight(1f))
                        }
                    } else {
                        SummaryCardsRow(
                            totalAmount = state.totalAmount,
                            monthlyAmount = state.monthlyAmount,
                            modifier = Modifier.padding(
                                horizontal = 16.dp, vertical = 16.dp
                            )
                        )
                    }
                }

                // ── AI Insights ───────────────────────────────────
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    InsightCard(
                        insightState = insightState,
                        onRefresh = {
                            // Build category totals from current expenses
                            val categoryTotals = state.expenses
                                .groupBy { it.category }
                                .mapValues { (_, expenses) ->
                                    expenses.sumOf { it.amount }
                                }
                            viewModel.loadInsights(
                                categoryTotals = categoryTotals,
                                monthlyTotal = state.monthlyAmount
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
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent Expenses",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (state.expenses.size > 5) {
                            TextButton(onClick = { /* future: see all */ }) {
                                Text("See All")
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // ── Content ───────────────────────────────────────
                if (state.isLoading) {
                    items(3) { ShimmerExpenseCard() }
                } else if (state.expenses.isEmpty()) {
                    item {
                        EmptyExpenseState(onAddClick = onNavigateToAdd)
                    }
                } else {
                    val sorted = state.expenses.sortedByDescending { it.date }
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

fun getGreeting(): String {
    return when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 0..11 -> "Good morning! 👋"
        in 12..16 -> "Good afternoon! 👋"
        else -> "Good evening! 👋"
    }
}
