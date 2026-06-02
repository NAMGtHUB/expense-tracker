package com.nj2407.expensetracker.data.remote.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.nj2407.expensetracker.domain.model.Expense
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreService @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private fun getExpenseCollection(userId: String) =
        firestore.collection("users").document(userId).collection("expenses")

    suspend fun addExpense(expense: Expense): Result<Unit> {
        return try {
            getExpenseCollection(expense.userId)
                .document(expense.id)
                .set(expense.toFirestoreMap())
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateExpense(expense: Expense): Result<Unit> {
        return try {
            getExpenseCollection(expense.userId)
                .document(expense.id)
                .update(expense.toFirestoreMap())
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteExpense(expenseId: String, userId: String): Result<Unit> {
        return try {
            getExpenseCollection(userId)
                .document(expenseId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncExpenses(userId: String): Result<List<Expense>> {
        return try {
            val snapshot = getExpenseCollection(userId).get().await()
            val expenses = snapshot.documents.mapNotNull { doc ->
                fromFirestoreDocument(doc.data ?: emptyMap(), doc.id)
            }
            Result.success(expenses)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * MAPPING EXPLANATION:
     * Firestore documents are Map<String, Any>. We manually map fields to avoid
     * reflection issues and to handle potential missing fields with defaults.
     */
    private fun Expense.toFirestoreMap(): Map<String, Any> {
        return mapOf(
            "title" to title,
            "amount" to amount,
            "category" to category,
            "date" to date,
            "notes" to notes,
            "userId" to userId
        )
    }

    private fun fromFirestoreDocument(data: Map<String, Any>, id: String): Expense? {
        return try {
            Expense(
                id = id,
                title = data["title"] as? String ?: "",
                amount = (data["amount"] as? Number)?.toDouble() ?: 0.0,
                category = data["category"] as? String ?: "",
                date = (data["date"] as? Long) ?: 0L,
                notes = data["notes"] as? String ?: "",
                userId = data["userId"] as? String ?: ""
            )
        } catch (e: Exception) {
            null
        }
    }
}
