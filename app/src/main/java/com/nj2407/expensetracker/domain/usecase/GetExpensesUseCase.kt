// domain/usecase/GetExpensesUseCase.kt

package com.nj2407.expensetracker.domain.usecase

import com.nj2407.expensetracker.domain.model.Expense
import com.nj2407.expensetracker.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetExpensesUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {
    operator fun invoke(userId: String): Flow<List<Expense>> {
        return repository.getAllExpenses(userId)
    }
}