// domain/usecase/DeleteExpenseUseCase.kt

package com.nj2407.expensetracker.domain.usecase

import com.nj2407.expensetracker.domain.repository.ExpenseRepository
import javax.inject.Inject

class DeleteExpenseUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {
    suspend operator fun invoke(expenseId: String): Result<Unit> {
        return repository.deleteExpense(expenseId)
    }
}