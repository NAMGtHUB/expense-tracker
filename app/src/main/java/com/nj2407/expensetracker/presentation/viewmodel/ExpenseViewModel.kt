package com.nj2407.expensetracker.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.nj2407.expensetracker.data.repository.InsightsRepository
import com.nj2407.expensetracker.domain.model.Category
import com.nj2407.expensetracker.domain.model.Expense
import com.nj2407.expensetracker.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class ExpenseViewModel @Inject constructor(
    private val getExpensesUseCase: GetExpensesUseCase,
    private val addExpenseUseCase: AddExpenseUseCase,
    private val updateExpenseUseCase: UpdateExpenseUseCase,
    private val deleteExpenseUseCase: DeleteExpenseUseCase,
    private val insightsRepository: InsightsRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _expenseListState = MutableStateFlow(ExpenseListState())
    val expenseListState: StateFlow<ExpenseListState> = _expenseListState.asStateFlow()

    private val _operationState = MutableStateFlow<ExpenseUiState>(ExpenseUiState.Idle)
    val operationState: StateFlow<ExpenseUiState> = _operationState.asStateFlow()

    private val _selectedExpense = MutableStateFlow<Expense?>(null)
    val selectedExpense: StateFlow<Expense?> = _selectedExpense.asStateFlow()

    private val _insightState = MutableStateFlow<InsightState>(InsightState.Idle)
    val insightState: StateFlow<InsightState> = _insightState.asStateFlow()

    fun loadExpenses(userId: String) {
        _expenseListState.update { it.copy(isLoading = true) }
        getExpensesUseCase(userId)
            .onEach { expenses ->
                val total = expenses.sumOf { it.amount }
                val monthly = calculateMonthlyAmount(expenses)
                _expenseListState.update { 
                    it.copy(
                        expenses = expenses, 
                        isLoading = false,
                        totalAmount = total,
                        monthlyAmount = monthly
                    ) 
                }
            }
            .catch { e ->
                _expenseListState.update { it.copy(isLoading = false, error = e.message) }
            }
            .launchIn(viewModelScope)
    }

    private fun calculateMonthlyAmount(expenses: List<Expense>): Double {
        val calendar = Calendar.getInstance()
        val currentMonth = calendar.get(Calendar.MONTH)
        val currentYear = calendar.get(Calendar.YEAR)
        
        return expenses.filter {
            calendar.timeInMillis = it.date
            calendar.get(Calendar.MONTH) == currentMonth && 
            calendar.get(Calendar.YEAR) == currentYear
        }.sumOf { it.amount }
    }

    fun addExpense(title: String, amount: Double, category: Category, date: Long, notes: String, userId: String) {
        viewModelScope.launch {
            _operationState.value = ExpenseUiState.Loading
            val expense = Expense(
                id = UUID.randomUUID().toString(),
                title = title,
                amount = amount,
                category = category.name,
                date = date,
                notes = notes,
                userId = userId
            )
            addExpenseUseCase(expense).fold(
                onSuccess = { _operationState.value = ExpenseUiState.Success("Expense added successfully") },
                onFailure = { _operationState.value = ExpenseUiState.Error(it.message ?: "Failed to add expense") }
            )
        }
    }

    fun updateExpense(expense: Expense) {
        viewModelScope.launch {
            _operationState.value = ExpenseUiState.Loading
            updateExpenseUseCase(expense).fold(
                onSuccess = { _operationState.value = ExpenseUiState.Success("Expense updated successfully") },
                onFailure = { _operationState.value = ExpenseUiState.Error(it.message ?: "Failed to update expense") }
            )
        }
    }

    fun deleteExpense(expenseId: String) {
        viewModelScope.launch {
            _operationState.value = ExpenseUiState.Loading
            deleteExpenseUseCase(expenseId).fold(
                onSuccess = { _operationState.value = ExpenseUiState.Success("Expense deleted successfully") },
                onFailure = { _operationState.value = ExpenseUiState.Error(it.message ?: "Failed to delete expense") }
            )
        }
    }

    fun selectExpense(expense: Expense) {
        _selectedExpense.value = expense
    }

    fun clearOperationState() {
        _operationState.value = ExpenseUiState.Idle
    }

    fun loadInsights(categoryTotals: Map<String, Double>, monthlyTotal: Double) {
        if (categoryTotals.isEmpty() || monthlyTotal == 0.0) {
            _insightState.value = InsightState.Error("Add some expenses first")
            return
        }
        viewModelScope.launch {
            _insightState.value = InsightState.Loading
            val result = insightsRepository.getSpendingInsights(
                categoryTotals = categoryTotals,
                monthlyTotal = monthlyTotal
            )
            _insightState.value = result.fold(
                onSuccess = { InsightState.Success(it) },
                onFailure = { InsightState.Error(
                    it.message ?: "Something went wrong"
                )}
            )
        }
    }

    fun getCurrentUserName(): String {
        return FirebaseAuth.getInstance().currentUser?.displayName ?: "User"
    }

    fun getCurrentUserId(): String {
        return FirebaseAuth.getInstance().currentUser?.uid ?: ""
    }
}
