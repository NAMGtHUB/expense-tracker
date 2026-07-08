package com.nj2407.expensetracker.domain.repository

import com.google.firebase.auth.FirebaseUser

interface AuthRepository {
    suspend fun signIn(email: String, password: String): Result<FirebaseUser?>
    suspend fun signUp(name: String, email: String, password: String): Result<FirebaseUser?>
    fun signOut()
    fun getCurrentUser(): FirebaseUser?
    fun isUserLoggedIn(): Boolean
    suspend fun sendPasswordResetEmail(email: String): Result<Unit>
}
