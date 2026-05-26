package com.nj2407.expensetracker.domain.usecase.auth

import com.nj2407.expensetracker.domain.repository.AuthRepository
import javax.inject.Inject

class SignOutUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    operator fun invoke() {
        repository.signOut()
    }
}
