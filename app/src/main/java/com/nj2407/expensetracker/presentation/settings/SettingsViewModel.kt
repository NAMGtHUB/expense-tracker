package com.nj2407.expensetracker.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.nj2407.expensetracker.data.local.database.ExpenseDatabase
import com.nj2407.expensetracker.utils.UserPreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesManager: UserPreferencesManager,
    private val expenseDatabase: ExpenseDatabase
) : ViewModel() {

    // Collect dark mode from DataStore as StateFlow
    val isDarkMode: StateFlow<Boolean> = preferencesManager.isDarkMode
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setDarkMode(enabled)
        }
    }

    fun logout(onLogoutComplete: () -> Unit) {
        viewModelScope.launch {
            // 1. Clear local Room database
            expenseDatabase.expenseDao().deleteAllExpenses()
            // 2. Sign out from Firebase
            FirebaseAuth.getInstance().signOut()
            // 3. Notify UI to navigate to Auth
            onLogoutComplete()
        }
    }

    fun getCurrentUserEmail(): String {
        return FirebaseAuth.getInstance()
            .currentUser?.email ?: "Unknown"
    }

    fun getUserInitials(): String {
        val email = getCurrentUserEmail()
        return if (email.length >= 2) {
            email.take(2).uppercase()
        } else {
            email.uppercase()
        }
    }
}
