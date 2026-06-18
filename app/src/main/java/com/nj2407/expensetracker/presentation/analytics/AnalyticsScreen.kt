package com.nj2407.expensetracker.presentation.analytics

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.firebase.auth.FirebaseAuth
import com.nj2407.expensetracker.presentation.components.BarChartSection
import com.nj2407.expensetracker.presentation.components.CategoryLegendItem
import com.nj2407.expensetracker.presentation.components.PieChartSection
import com.nj2407.expensetracker.presentation.theme.extendedColors
import java.text.NumberFormat
import java.util.Locale

@Composable
fun AnalyticsScreen(
    viewModel: AnalyticsViewModel
) {
    val categoryBreakdown by viewModel.categoryBreakdown.collectAsStateWithLifecycle()
    val monthlyTotals by viewModel.monthlyTotals.collectAsStateWithLifecycle()
    val totalThisMonth by viewModel.totalThisMonth.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    
    val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    LaunchedEffect(userId) {
        if (userId.isNotBlank()) {
            viewModel.loadData(userId)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.statusBars
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                CircularProgressIndicator(modifier = Modifier.align(androidx.compose.ui.Alignment.Center))
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                // 1. Top header
                item {
                    Text(
                        text = "Analytics",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(
                            start = 16.dp, end = 16.dp, top = 24.dp, bottom = 4.dp
                        )
                    )
                }

                // 2. This month total
                item {
                    Text(
                        text = formatAmount(totalThisMonth),
                        style = MaterialTheme.typography.displaySmall
                            .copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Text(
                        text = "spent this month",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(
                            horizontal = 16.dp, vertical = 4.dp
                        )
                    )
                }

                // 3. Spending by category title
                item {
                    Text(
                        text = "Spending by Category",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(
                            start = 16.dp, top = 24.dp, bottom = 8.dp
                        )
                    )
                }

                // 4. Pie chart
                item {
                    val categoryNames = categoryBreakdown.keys.toList()
                    val categoryColors = categoryNames.map { getCategoryColorByName(it) }
                    
                    PieChartSection(
                        categoryBreakdown = categoryBreakdown,
                        categoryColors = categoryColors
                    )
                }

                // 5. Category legend items
                val total = categoryBreakdown.values.sum()
                items(categoryBreakdown.entries.toList()) { (category, amount) ->
                    val percentage = if (total > 0)
                        ((amount / total) * 100).toFloat() else 0f
                    CategoryLegendItem(
                        categoryName = category,
                        amount = amount,
                        percentage = percentage,
                        color = getCategoryColorByName(category),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                // 6. Monthly comparison title
                item {
                    Text(
                        text = "Monthly Comparison",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(
                            start = 16.dp, top = 24.dp, bottom = 8.dp
                        )
                    )
                }

                // 7. Bar chart
                item {
                    BarChartSection(monthlyTotals = monthlyTotals)
                }

                // 8. Bottom spacer
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
fun getCategoryColorList(): List<Color> {
    val ext = MaterialTheme.extendedColors
    return listOf(
        ext.categoryFood,
        ext.categoryTransport,
        ext.categoryShopping,
        ext.categoryEntertainment,
        ext.categoryHealth,
        ext.categoryBills,
        ext.categoryEducation,
        ext.categoryOther
    )
}

@Composable
fun getCategoryColorByName(category: String): Color {
    val ext = MaterialTheme.extendedColors
    return when (category.uppercase()) {
        "FOOD" -> ext.categoryFood
        "TRANSPORT" -> ext.categoryTransport
        "SHOPPING" -> ext.categoryShopping
        "ENTERTAINMENT" -> ext.categoryEntertainment
        "HEALTH" -> ext.categoryHealth
        "BILLS" -> ext.categoryBills
        "EDUCATION" -> ext.categoryEducation
        else -> ext.categoryOther
    }
}

fun formatAmount(amount: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    return format.format(amount)
}
