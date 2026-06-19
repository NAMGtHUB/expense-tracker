package com.nj2407.expensetracker.domain.usecase

import com.nj2407.expensetracker.domain.model.Expense
import com.nj2407.expensetracker.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class FakeExpenseRepository : ExpenseRepository {

    private val expenses = mutableListOf<Expense>()
    var shouldReturnError: Boolean = false

    override fun getAllExpenses(userId: String): Flow<List<Expense>> {
        return flowOf(expenses).map { list ->
            list.filter { it.userId == userId }
        }
    }

    override suspend fun addExpense(expense: Expense): Result<Unit> {
        return if (shouldReturnError) {
            Result.failure(Exception("Simulated repository error"))
        } else {
            expenses.add(expense)
            Result.success(Unit)
        }
    }

    override suspend fun updateExpense(expense: Expense): Result<Unit> {
        return if (shouldReturnError) {
            Result.failure(Exception("Simulated repository error"))
        } else {
            val index = expenses.indexOfFirst { it.id == expense.id }
            if (index != -1) {
                expenses[index] = expense
            }
            Result.success(Unit)
        }
    }

    override suspend fun deleteExpense(expenseId: String): Result<Unit> {
        expenses.removeIf { it.id == expenseId }
        return Result.success(Unit)
    }

    override suspend fun getExpenseById(expenseId: String): Expense? {
        return expenses.find { it.id == expenseId }
    }

    override suspend fun syncFromFirestore(userId: String): Result<Unit> {
        return Result.success(Unit)
    }

    // Helper for testing
    fun getInternalList() = expenses
}
