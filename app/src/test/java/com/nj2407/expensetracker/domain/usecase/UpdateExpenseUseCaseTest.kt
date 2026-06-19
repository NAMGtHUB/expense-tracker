package com.nj2407.expensetracker.domain.usecase

import com.nj2407.expensetracker.domain.model.Expense
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class UpdateExpenseUseCaseTest {

    private lateinit var updateExpenseUseCase: UpdateExpenseUseCase
    private lateinit var fakeRepository: FakeExpenseRepository

    @Before
    fun setUp() {
        fakeRepository = FakeExpenseRepository()
        updateExpenseUseCase = UpdateExpenseUseCase(fakeRepository)
    }

    @Test
    fun test_blankTitle_returnsFailure() = runTest {
        // Create expense with title = ""
        val expense = Expense(
            id = "1",
            title = "",
            amount = 100.0,
            category = "Food",
            date = System.currentTimeMillis(),
            notes = "",
            userId = "user1"
        )
        val result = updateExpenseUseCase(expense)
        
        // Assert result.isFailure is true
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("Title") == true)
    }

    @Test
    fun test_zeroAmount_returnsFailure() = runTest {
        // Create expense with amount = 0.0
        val expense = Expense(
            id = "1",
            title = "Lunch",
            amount = 0.0,
            category = "Food",
            date = System.currentTimeMillis(),
            notes = "",
            userId = "user1"
        )
        val result = updateExpenseUseCase(expense)
        
        // Assert result.isFailure is true
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("Amount") == true)
    }

    @Test
    fun test_validExpense_returnsSuccess() = runTest {
        // Create valid expense
        val expense = Expense(
            id = "1",
            title = "Lunch",
            amount = 250.0,
            category = "Food",
            date = System.currentTimeMillis(),
            notes = "",
            userId = "user1"
        )
        val result = updateExpenseUseCase(expense)
        
        // Assert result.isSuccess is true
        assertTrue(result.isSuccess)
    }

    @Test
    fun test_validExpense_updatesRepository() = runTest {
        // Pre-populate fake repo with an expense
        val originalExpense = Expense(
            id = "1",
            title = "Old Lunch",
            amount = 200.0,
            category = "Food",
            date = System.currentTimeMillis(),
            notes = "",
            userId = "user1"
        )
        fakeRepository.addExpense(originalExpense)

        // Call useCase with modified version (same id, different title)
        val updatedExpense = originalExpense.copy(title = "New Lunch")
        updateExpenseUseCase(updatedExpense)
        
        // Assert the fake repository's list has the updated title
        val storedExpense = fakeRepository.getExpenseById("1")
        assertEquals("New Lunch", storedExpense?.title)
    }
}
