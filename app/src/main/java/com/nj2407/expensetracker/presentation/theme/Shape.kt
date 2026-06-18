package com.nj2407.expensetracker.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

object AppCornerRadius {
    val Chip = 8.dp
    val Card = 16.dp
    val Dialog = 20.dp
    val Button = 12.dp
    val BottomSheet = 24.dp
}
