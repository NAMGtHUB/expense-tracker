package com.nj2407.expensetracker.domain.usecase.auth

import com.google.firebase.auth.FirebaseUser
import com.nj2407.expensetracker.domain.repository.AuthRepository
import javax.inject.Inject

class SignUpUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(name: String, email: String, password: String): Result<FirebaseUser?> {
        return repository.signUp(name, email, password)
    }
}
