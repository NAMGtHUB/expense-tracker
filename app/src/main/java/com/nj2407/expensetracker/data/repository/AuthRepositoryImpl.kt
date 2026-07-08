package com.nj2407.expensetracker.data.repository

import com.google.firebase.auth.FirebaseUser
import com.nj2407.expensetracker.data.remote.firebase.AuthService
import com.nj2407.expensetracker.domain.repository.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authService: AuthService
) : AuthRepository {
    override suspend fun signIn(email: String, password: String): Result<FirebaseUser?> {
        return authService.signIn(email, password)
    }

    override suspend fun signUp(name: String, email: String, password: String): Result<FirebaseUser?> {
        return authService.signUp(name, email, password)
    }

    override fun signOut() {
        authService.signOut()
    }

    override fun getCurrentUser(): FirebaseUser? {
        return authService.getCurrentUser()
    }

    override fun isUserLoggedIn(): Boolean {
        return authService.isUserLoggedIn()
    }

    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        return authService.sendPasswordResetEmail(email)
    }
}
