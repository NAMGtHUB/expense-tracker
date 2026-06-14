package com.nj2407.expensetracker.presentation.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nj2407.expensetracker.presentation.viewmodel.InsightState

@Composable
fun InsightCard(
    insightState: InsightState,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "AI Spending Insights",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            when (insightState) {
                is InsightState.Idle -> {
                    Text("Tap refresh to get AI insights based on your spending.")
                }
                is InsightState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }
                is InsightState.Success -> {
                    insightState.insights.forEach { insight ->
                        Text("• $insight")
                    }
                }
                is InsightState.Error -> {
                    Text("Error: ${insightState.message}", color = MaterialTheme.colorScheme.error)
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Button(
                onClick = onRefresh,
                enabled = insightState !is InsightState.Loading
            ) {
                Text("Refresh Insights")
            }
        }
    }
}
