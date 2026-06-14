// presentation/viewmodel/ExpenseUiState.kt

package com.nj2407.expensetracker.presentation.viewmodel

import com.nj2407.expensetracker.domain.model.Expense

// Sealed class = only these exact states are possible. Nothing else.
sealed class ExpenseUiState {
    object Idle : ExpenseUiState()         // nothing happening
    object Loading : ExpenseUiState()      // spinner showing
    data class Success(val message: String) : ExpenseUiState()      // operation completed
    data class Error(val message: String) : ExpenseUiState()  // something went wrong
}

// Separate data holder for the screen's content
data class ExpenseListState(
    val expenses: List<Expense> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val totalAmount: Double = 0.0,
    val monthlyAmount: Double = 0.0
)

sealed class InsightState {
    object Idle : InsightState()
    object Loading : InsightState()
    data class Success(val insights: List<String>) : InsightState()
    data class Error(val message: String) : InsightState()
}