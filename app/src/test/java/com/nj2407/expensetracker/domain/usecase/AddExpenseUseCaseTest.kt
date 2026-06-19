package com.nj2407.expensetracker.domain.usecase

import com.nj2407.expensetracker.domain.model.Expense
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AddExpenseUseCaseTest {

    private lateinit var addExpenseUseCase: AddExpenseUseCase
    private lateinit var fakeRepository: FakeExpenseRepository

    @Before
    fun setUp() {
        fakeRepository = FakeExpenseRepository()
        addExpenseUseCase = AddExpenseUseCase(fakeRepository)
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
        val result = addExpenseUseCase(expense)
        
        // Assert result.isFailure is true
        assertTrue(result.isFailure)
        // Assert exception message contains "Title"
        assertTrue(result.exceptionOrNull()?.message?.contains("Title") == true)
    }

    @Test
    fun test_zeroAmount_returnsFailure() = runTest {
        // Create expense with valid title, amount = 0.0
        val expense = Expense(
            id = "1",
            title = "Lunch",
            amount = 0.0,
            category = "Food",
            date = System.currentTimeMillis(),
            notes = "",
            userId = "user1"
        )
        val result = addExpenseUseCase(expense)
        
        // Assert result.isFailure is true
        assertTrue(result.isFailure)
        // Assert exception message contains "Amount"
        assertTrue(result.exceptionOrNull()?.message?.contains("Amount") == true)
    }

    @Test
    fun test_negativeAmount_returnsFailure() = runTest {
        // Create expense with amount = -50.0
        val expense = Expense(
            id = "1",
            title = "Lunch",
            amount = -50.0,
            category = "Food",
            date = System.currentTimeMillis(),
            notes = "",
            userId = "user1"
        )
        val result = addExpenseUseCase(expense)
        
        // Assert result.isFailure is true
        assertTrue(result.isFailure)
    }

    @Test
    fun test_validExpense_returnsSuccess() = runTest {
        // Create expense with valid title and amount = 250.0
        val expense = Expense(
            id = "1",
            title = "Lunch",
            amount = 250.0,
            category = "Food",
            date = System.currentTimeMillis(),
            notes = "",
            userId = "user1"
        )
        val result = addExpenseUseCase(expense)
        
        // Assert result.isSuccess is true
        assertTrue(result.isSuccess)
    }

    @Test
    fun test_validExpense_callsRepository() = runTest {
        // Create valid expense, call useCase(expense)
        val expense = Expense(
            id = "1",
            title = "Lunch",
            amount = 250.0,
            category = "Food",
            date = System.currentTimeMillis(),
            notes = "",
            userId = "user1"
        )
        addExpenseUseCase(expense)
        
        // Assert the fake repository's internal list now contains that expense
        assertTrue(fakeRepository.getInternalList().contains(expense))
    }

    @Test
    fun test_repositoryFailure_propagates() = runTest {
        // Set fakeRepository.shouldReturnError = true
        fakeRepository.shouldReturnError = true
        val expense = Expense(
            id = "1",
            title = "Lunch",
            amount = 250.0,
            category = "Food",
            date = System.currentTimeMillis(),
            notes = "",
            userId = "user1"
        )
        val result = addExpenseUseCase(expense)
        
        // Assert result.isFailure is true
        assertTrue(result.isFailure)
        assertEquals("Simulated repository error", result.exceptionOrNull()?.message)
    }
}
