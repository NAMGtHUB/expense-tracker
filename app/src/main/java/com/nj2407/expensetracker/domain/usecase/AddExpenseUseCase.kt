// domain/usecase/AddExpenseUseCase.kt

package com.nj2407.expensetracker.domain.usecase

import com.nj2407.expensetracker.domain.model.Expense
import com.nj2407.expensetracker.domain.repository.ExpenseRepository
import javax.inject.Inject

class AddExpenseUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {
    suspend operator fun invoke(expense: Expense): Result<Unit> {
        // Business logic validation lives HERE, not in the ViewModel
        if (expense.title.isBlank()) {
            return Result.failure(Exception("Title cannot be empty"))
        }
        if (expense.amount <= 0) {
            return Result.failure(Exception("Amount must be greater than zero"))
        }
        return repository.addExpense(expense)
    }
}