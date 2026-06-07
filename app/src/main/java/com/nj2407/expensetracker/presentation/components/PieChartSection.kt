package com.nj2407.expensetracker.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.patrykandpatrick.vico.compose.common.Fill
import com.patrykandpatrick.vico.compose.pie.PieChart
import com.patrykandpatrick.vico.compose.pie.PieChartHost
import com.patrykandpatrick.vico.compose.pie.data.PieChartModelProducer
import com.patrykandpatrick.vico.compose.pie.data.pieSeries
import com.patrykandpatrick.vico.compose.pie.rememberPieChart

@Composable
fun PieChartSection(
    categoryBreakdown: Map<String, Double>,
    categoryColors: List<Color>,
    modifier: Modifier = Modifier
) {
    if (categoryBreakdown.isEmpty()) return

    val modelProducer = remember { PieChartModelProducer() }

    LaunchedEffect(categoryBreakdown) {
        modelProducer.runTransaction {
            pieSeries {
                series(categoryBreakdown.values)
            }
        }
    }

    PieChartHost(
        chart = rememberPieChart(
            sliceProvider = PieChart.SliceProvider.series(
                categoryColors.map { color -> PieChart.Slice(fill = Fill(color)) }
            )
        ),
        modelProducer = modelProducer,
        modifier = modifier
            .fillMaxWidth()
            .height(250.dp)
            .padding(horizontal = 16.dp)
    )
}
