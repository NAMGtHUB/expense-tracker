// domain/repository/ExpenseRepository.kt

package com.nj2407.expensetracker.domain.repository

import com.nj2407.expensetracker.domain.model.Expense
import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {

    // Get all expenses for the current user as a real-time stream
    fun getAllExpenses(userId: String): Flow<List<Expense>>

    // Add a new expense
    suspend fun addExpense(expense: Expense): Result<Unit>

    // Update an existing expense
    suspend fun updateExpense(expense: Expense): Result<Unit>

    // Delete an expense
    suspend fun deleteExpense(expenseId: String): Result<Unit>

    // Get a single expense by ID
    suspend fun getExpenseById(expenseId: String): Expense?

    // Sync all data from cloud to local
    suspend fun syncFromFirestore(userId: String): Result<Unit>
}