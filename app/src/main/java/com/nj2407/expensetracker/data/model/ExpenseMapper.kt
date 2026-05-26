package com.nj2407.expensetracker.data.model

import com.nj2407.expensetracker.data.local.entity.ExpenseEntity
import com.nj2407.expensetracker.domain.model.Expense

fun ExpenseEntity.toDomain(): Expense {
    return Expense(
        id = id,
        title = title,
        amount = amount,
        category = category,
        date = date,
        notes = notes,
        userId = userId
    )
}

fun Expense.toEntity(): ExpenseEntity {
    return ExpenseEntity(
        id = id,
        title = title,
        amount = amount,
        category = category,
        date = date,
        notes = notes,
        userId = userId
    )
}
