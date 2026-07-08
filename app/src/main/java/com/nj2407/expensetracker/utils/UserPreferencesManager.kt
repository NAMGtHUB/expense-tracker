package com.nj2407.expensetracker.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

// Creates a single DataStore instance tied to the app context
// This delegate ensures only ONE instance exists app-wide
private val Context.dataStore: DataStore<Preferences>
        by preferencesDataStore(name = "user_preferences")

@Singleton
class UserPreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val DARK_MODE_KEY = booleanPreferencesKey("dark_mode")
        private val MONTHLY_BUDGET_KEY = doublePreferencesKey("monthly_budget")
    }

    // Exposes dark mode as a Flow — UI observes this automatically
    val isDarkMode: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[DARK_MODE_KEY] ?: false
        }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[DARK_MODE_KEY] = enabled
        }
    }

    val monthlyBudget: Flow<Double> = context.dataStore.data
        .map { it[MONTHLY_BUDGET_KEY] ?: 0.0 }

    suspend fun setMonthlyBudget(amount: Double) {
        context.dataStore.edit {
            it[MONTHLY_BUDGET_KEY] = amount
        }
    }
}