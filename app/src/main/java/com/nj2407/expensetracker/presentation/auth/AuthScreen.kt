package com.nj2407.expensetracker.presentation.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.nj2407.expensetracker.presentation.viewmodel.AuthViewModel

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Login", "Sign Up")

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { 
                        selectedTab = index 
                        viewModel.resetState()
                    },
                    text = { Text(title) }
                )
            }
        }
        
        when (selectedTab) {
            0 -> LoginScreen(viewModel = viewModel, onSuccess = onAuthSuccess)
            1 -> SignupScreen(viewModel = viewModel, onSuccess = onAuthSuccess)
        }
    }
}
