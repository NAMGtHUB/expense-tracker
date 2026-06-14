package com.nj2407.expensetracker.data.repository

import com.nj2407.expensetracker.BuildConfig
import com.nj2407.expensetracker.data.remote.api.GeminiApiService
import com.nj2407.expensetracker.data.remote.api.GeminiContent
import com.nj2407.expensetracker.data.remote.api.GeminiPart
import com.nj2407.expensetracker.data.remote.api.GeminiRequest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InsightsRepository @Inject constructor(
    private val geminiApiService: GeminiApiService
) {
    suspend fun getSpendingInsights(
        categoryTotals: Map<String, Double>,
        monthlyTotal: Double,
        currency: String = "INR"
    ): Result<List<String>> {
        return try {
            val prompt = buildPrompt(
                categoryTotals, monthlyTotal, currency
            )
            val request = GeminiRequest(
                contents = listOf(
                    GeminiContent(
                        role = "user",
                        parts = listOf(GeminiPart(text = prompt))
                    )
                )
            )
            val response = geminiApiService.generateInsights(
                apiKey = BuildConfig.GEMINI_API_KEY,
                request = request
            )

            // Parse the response into a list of bullet points
            val rawText = response.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull()
                ?.text
                ?: return Result.failure(
                    Exception("No insights returned")
                )

            val insights = parseInsights(rawText)
            Result.success(insights)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun buildPrompt(
        categoryTotals: Map<String, Double>,
        monthlyTotal: Double,
        currency: String
    ): String {
        val breakdown = categoryTotals.entries
            .sortedByDescending { it.value }
            .joinToString("\n") { (category, amount) ->
                val percentage = if (monthlyTotal > 0)
                    ((amount / monthlyTotal) * 100).toInt() else 0
                "- $category: $currency ${
                    String.format("%.2f", amount)
                } ($percentage%)"
            }

        return """
            You are a personal finance advisor analyzing spending data.
            
            My spending this month (Total: $currency ${
            String.format("%.2f", monthlyTotal)
        }):
            $breakdown
            
            Give me exactly 3 short, practical insights about my spending.
            Rules:
            - Each insight must be on its own line
            - Start each line with a bullet point "•"
            - Maximum 15 words per insight
            - Be specific to the actual categories shown
            - Be direct and actionable
            - No introductory text, just the 3 bullet points
        """.trimIndent()
    }

    private fun parseInsights(rawText: String): List<String> {
        return rawText
            .lines()
            .map { it.trim() }
            .filter { it.startsWith("•") || it.startsWith("-") }
            .map { it.removePrefix("•").removePrefix("-").trim() }
            .filter { it.isNotBlank() }
            .take(3)
            .ifEmpty {
                // Fallback if Gemini doesn't follow bullet format
                rawText.lines()
                    .filter { it.isNotBlank() }
                    .take(3)
            }
    }
}