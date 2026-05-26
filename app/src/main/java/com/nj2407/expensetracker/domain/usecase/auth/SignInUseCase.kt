package com.nj2407.expensetracker.domain.usecase.auth

import com.google.firebase.auth.FirebaseUser
import com.nj2407.expensetracker.domain.repository.AuthRepository
import javax.inject.Inject

class SignInUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<FirebaseUser?> {
        return repository.signIn(email, password)
    }
}
