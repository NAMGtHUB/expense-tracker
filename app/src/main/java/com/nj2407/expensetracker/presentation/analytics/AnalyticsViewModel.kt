package com.nj2407.expensetracker.presentation.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nj2407.expensetracker.domain.usecase.GetExpensesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val getExpensesUseCase: GetExpensesUseCase
) : ViewModel() {

    private val _categoryBreakdown = MutableStateFlow<Map<String, Double>>(emptyMap())
    val categoryBreakdown: StateFlow<Map<String, Double>> = _categoryBreakdown.asStateFlow()

    private val _monthlyTotals = MutableStateFlow<Map<String, Double>>(emptyMap())
    val monthlyTotals: StateFlow<Map<String, Double>> = _monthlyTotals.asStateFlow()

    private val _totalThisMonth = MutableStateFlow(0.0)
    val totalThisMonth: StateFlow<Double> = _totalThisMonth.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun loadData(userId: String) {
        if (userId.isBlank()) return
        
        _isLoading.value = true
        getExpensesUseCase(userId)
            .onEach { expenses ->
                val calendar = Calendar.getInstance()
                val currentMonth = calendar.get(Calendar.MONTH)
                val currentYear = calendar.get(Calendar.YEAR)

                // 1. Category Breakdown (All time)
                _categoryBreakdown.value = expenses.groupBy { it.category }
                    .mapValues { entry -> entry.value.sumOf { it.amount } }

                // 2. Total This Month
                _totalThisMonth.value = expenses.filter {
                    calendar.timeInMillis = it.date
                    calendar.get(Calendar.MONTH) == currentMonth && calendar.get(Calendar.YEAR) == currentYear
                }.sumOf { it.amount }

                // 3. Monthly Totals (Last 6 Months)
                val monthFormat = SimpleDateFormat("MMM", Locale.getDefault())
                val last6Months = (0..5).map { i ->
                    val cal = Calendar.getInstance()
                    cal.add(Calendar.MONTH, -i)
                    val monthKey = monthFormat.format(cal.time)
                    val month = cal.get(Calendar.MONTH)
                    val year = cal.get(Calendar.YEAR)
                    
                    val total = expenses.filter {
                        calendar.timeInMillis = it.date
                        calendar.get(Calendar.MONTH) == month && calendar.get(Calendar.YEAR) == year
                    }.sumOf { it.amount }
                    
                    monthKey to total
                }.reversed().toMap()
                
                _monthlyTotals.value = last6Months
                _isLoading.value = false
            }
            .catch { 
                _isLoading.value = false
            }
            .launchIn(viewModelScope)
    }
}
