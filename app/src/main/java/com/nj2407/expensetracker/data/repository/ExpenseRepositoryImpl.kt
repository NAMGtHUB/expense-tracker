package com.nj2407.expensetracker.data.repository

import android.util.Log
import com.nj2407.expensetracker.data.local.dao.ExpenseDao
import com.nj2407.expensetracker.data.model.toDomain
import com.nj2407.expensetracker.data.model.toEntity
import com.nj2407.expensetracker.data.remote.firebase.FirestoreService
import com.nj2407.expensetracker.domain.model.Expense
import com.nj2407.expensetracker.domain.repository.ExpenseRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExpenseRepositoryImpl @Inject constructor(
    private val expenseDao: ExpenseDao,
    private val firestoreService: FirestoreService
) : ExpenseRepository {

    // Repository scope for background tasks that should outlive the caller (e.g., Firestore writes)
    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * OFFLINE-FIRST REASONING:
     * Room is the single source of truth. The UI observes local data via Flow, 
     * ensuring immediate updates and 100% offline availability.
     * Firestore acts as a backup/sync layer that happens in the background.
     */
    override fun getAllExpenses(userId: String): Flow<List<Expense>> {
        return expenseDao.getAllExpenses(userId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun addExpense(expense: Expense): Result<Unit> {
        return try {
            // 1. Save to Room immediately
            expenseDao.insertExpense(expense.toEntity())
            
            // 2. Sync to Firestore async (don't block the return)
            repositoryScope.launch {
                firestoreService.addExpense(expense).onFailure {
                    Log.e("Sync", "Failed to add to Firestore: ${it.message}")
                    // TODO: Mark for retry in a sync queue
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateExpense(expense: Expense): Result<Unit> {
        return try {
            expenseDao.updateExpense(expense.toEntity())
            
            repositoryScope.launch {
                firestoreService.updateExpense(expense).onFailure {
                    Log.e("Sync", "Failed to update Firestore: ${it.message}")
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteExpense(expenseId: String): Result<Unit> {
        return try {
            val localExpense = expenseDao.getExpenseById(expenseId)
            if (localExpense != null) {
                val userId = localExpense.userId
                expenseDao.deleteExpense(localExpense)
                
                repositoryScope.launch {
                    firestoreService.deleteExpense(expenseId, userId).onFailure {
                        Log.e("Sync", "Failed to delete from Firestore: ${it.message}")
                    }
                }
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

    override suspend fun syncFromFirestore(userId: String): Result<Unit> {
        return try {
            val result = firestoreService.syncExpenses(userId)
            result.fold(
                onSuccess = { remoteExpenses ->
                    // Upsert remote data into Room
                    remoteExpenses.forEach { expense ->
                        expenseDao.insertExpense(expense.toEntity())
                    }
                    Result.success(Unit)
                },
                onFailure = { Result.failure(it) }
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
