// domain/model/Expense.kt

package com.nj2407.expensetracker.domain.model

data class Expense(
    val id: String = "",
    val title: String = "",
    val amount: Double = 0.0,
    val category: String = "",
    val date: Long = System.currentTimeMillis(), // stored as timestamp
    val notes: String = "",
    val userId: String = ""  // links expense to the logged-in user
)