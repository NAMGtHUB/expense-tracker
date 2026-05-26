package com.nj2407.expensetracker.data.repository

import com.nj2407.expensetracker.data.local.dao.ExpenseDao
import com.nj2407.expensetracker.data.model.toDomain
import com.nj2407.expensetracker.data.model.toEntity
import com.nj2407.expensetracker.domain.model.Expense
import com.nj2407.expensetracker.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ExpenseRepositoryImpl @Inject constructor(
    private val expenseDao: ExpenseDao
) : ExpenseRepository {

    override fun getAllExpenses(userId: String): Flow<List<Expense>> {
        return expenseDao.getAllExpenses(userId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun addExpense(expense: Expense): Result<Unit> {
        return try {
            expenseDao.insertExpense(expense.toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateExpense(expense: Expense): Result<Unit> {
        return try {
            expenseDao.updateExpense(expense.toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteExpense(expenseId: String): Result<Unit> {
        return try {
            val expense = expenseDao.getExpenseById(expenseId)
            if (expense != null) {
                expenseDao.deleteExpense(expense)
                Result.success(Unit)
            } else {
                Result.failure(Exception("Expense not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getExpenseById(expenseId: String): Expense? {
        return expenseDao.getExpenseById(expenseId)?.toDomain()
    }
}
