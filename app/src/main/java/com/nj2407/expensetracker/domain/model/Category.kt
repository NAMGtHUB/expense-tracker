// domain/model/Category.kt

package com.nj2407.expensetracker.domain.model

enum class Category(val displayName: String, val icon: String) {
    FOOD("Food", "🍔"),
    TRANSPORT("Transport", "🚗"),
    SHOPPING("Shopping", "🛍️"),
    ENTERTAINMENT("Entertainment", "🎬"),
    HEALTH("Health", "💊"),
    BILLS("Bills", "📄"),
    EDUCATION("Education", "📚"),
    OTHER("Other", "📦")
}