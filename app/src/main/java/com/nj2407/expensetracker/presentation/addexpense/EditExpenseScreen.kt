package com.nj2407.expensetracker.presentation.addexpense

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.nj2407.expensetracker.domain.model.Category
import com.nj2407.expensetracker.presentation.components.CategoryChip
import com.nj2407.expensetracker.presentation.viewmodel.ExpenseUiState
import com.nj2407.expensetracker.presentation.viewmodel.ExpenseViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditExpenseScreen(
    navController: NavController,
    viewModel: ExpenseViewModel,
    expenseId: String
) {
    val focusManager = LocalFocusManager.current
    val selectedExpense by viewModel.selectedExpense.collectAsStateWithLifecycle()
    
    var title by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    var selectedCategoryName by rememberSaveable { mutableStateOf(Category.OTHER.name) }
    var selectedDate by rememberSaveable { mutableLongStateOf(System.currentTimeMillis()) }
    var notes by rememberSaveable { mutableStateOf("") }
    
    var titleError by rememberSaveable { mutableStateOf(false) }
    var amountError by rememberSaveable { mutableStateOf(false) }

    val selectedCategory = remember(selectedCategoryName) {
        Category.valueOf(selectedCategoryName)
    }

    val operationState by viewModel.operationState.collectAsStateWithLifecycle()
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    
    var showDatePicker by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    // Initial load only if empty (prevents overwriting rememberSaveable on rotation)
    LaunchedEffect(selectedExpense) {
        if (title.isEmpty() && amount.isEmpty()) {
            selectedExpense?.let {
                title = it.title
                amount = it.amount.toString()
                selectedCategoryName = it.category
                selectedDate = it.date
                notes = it.notes
            }
        }
    }

    LaunchedEffect(operationState) {
        if (operationState is ExpenseUiState.Success) {
            navController.popBackStack()
            viewModel.clearOperationState()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.clearOperationState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Expense") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                    TextButton(
                        onClick = {
                            titleError = title.isBlank()
                            amountError = amount.toDoubleOrNull() == null || (amount.toDoubleOrNull() ?: 0.0) <= 0
                            
                            if (!titleError && !amountError && selectedExpense != null) {
                                viewModel.updateExpense(
                                    selectedExpense!!.copy(
                                        title = title,
                                        amount = amount.toDouble(),
                                        category = selectedCategoryName,
                                        date = selectedDate,
                                        notes = notes
                                    )
                                )
                            }
                        },
                        enabled = operationState !is ExpenseUiState.Loading
                    ) {
                        if (operationState is ExpenseUiState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        } else {
                            Text("SAVE", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { 
                    title = it
                    titleError = false
                },
                label = { Text("What did you spend on?") },
                modifier = Modifier.fillMaxWidth(),
                isError = titleError,
                supportingText = if (titleError) { { Text("Title is required") } } else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                )
            )

            OutlinedTextField(
                value = amount,
                onValueChange = { 
                    if (it.isEmpty() || it.toDoubleOrNull() != null) {
                        amount = it
                        amountError = false
                    }
                },
                label = { Text("Amount (₹)") },
                modifier = Modifier.fillMaxWidth(),
                prefix = { Text("₹") },
                isError = amountError,
                supportingText = if (amountError) { { Text("Enter a valid amount > 0") } } else null,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                )
            )

            Text("Category", style = MaterialTheme.typography.titleSmall)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(Category.values()) { category ->
                    CategoryChip(
                        category = category,
                        isSelected = selectedCategoryName == category.name,
                        onClick = { selectedCategoryName = category.name }
                    )
                }
            }

            OutlinedTextField(
                value = dateFormat.format(Date(selectedDate)),
                onValueChange = {},
                readOnly = true,
                label = { Text("Date") },
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.DateRange, contentDescription = "Select Date")
                    }
                }
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = { focusManager.clearFocus() }
                )
            )

            if (operationState is ExpenseUiState.Error) {
                Text(
                    (operationState as ExpenseUiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDate)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    selectedDate = datePickerState.selectedDateMillis ?: selectedDate
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Expense") },
            text = { Text("Are you sure you want to delete this expense?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteExpense(expenseId)
                    showDeleteDialog = false
                }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
