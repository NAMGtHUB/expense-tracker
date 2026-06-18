// presentation/navigation/AppNavigation.kt

package com.nj2407.expensetracker.presentation.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.nj2407.expensetracker.presentation.auth.AuthScreen
import com.nj2407.expensetracker.presentation.addexpense.AddExpenseScreen
import com.nj2407.expensetracker.presentation.addexpense.EditExpenseScreen
import com.nj2407.expensetracker.presentation.viewmodel.AuthViewModel
import com.nj2407.expensetracker.presentation.viewmodel.ExpenseViewModel

private val enterTransition = slideInHorizontally(
    initialOffsetX = { 300 },
    animationSpec = tween(300)
) + fadeIn(animationSpec = tween(300))

private val exitTransition = slideOutHorizontally(
    targetOffsetX = { -300 },
    animationSpec = tween(300)
) + fadeOut(animationSpec = tween(300))

private val popEnterTransition = slideInHorizontally(
    initialOffsetX = { -300 },
    animationSpec = tween(300)
) + fadeIn(animationSpec = tween(300))

private val popExitTransition = slideOutHorizontally(
    targetOffsetX = { 300 },
    animationSpec = tween(300)
) + fadeOut(animationSpec = tween(300))

@Composable
fun AppNavigation(
    navController: NavHostController,
    startDestination: String = Screen.Splash.route,
    authViewModel: AuthViewModel = hiltViewModel(),
    expenseViewModel: ExpenseViewModel = hiltViewModel()
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        composable(route = Screen.Splash.route) {
            SplashScreen(navController = navController, viewModel = authViewModel)
        }

        // ─── Auth ─────────────────────────────────────────
        composable(
            route = Screen.Auth.route,
            enterTransition = { enterTransition },
            exitTransition = { exitTransition },
            popEnterTransition = { popEnterTransition },
            popExitTransition = { popExitTransition }
        ) {
            AuthScreen(
                onAuthSuccess = {
                    navController.navigate("main") {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                }
            )
        }

        // ─── Main (with bottom nav) ───────────────────────
        composable(
            route = "main",
            enterTransition = { enterTransition },
            exitTransition = { exitTransition },
            popEnterTransition = { popEnterTransition },
            popExitTransition = { popExitTransition }
        ) {
            MainScreen(rootNavController = navController)
        }

        // ─── Add Expense ──────────────────────────────────
        composable(
            route = Screen.AddExpense.route,
            enterTransition = { enterTransition },
            exitTransition = { exitTransition },
            popEnterTransition = { popEnterTransition },
            popExitTransition = { popExitTransition }
        ) {
            AddExpenseScreen(navController = navController, viewModel = expenseViewModel)
        }

        // ─── Edit Expense (with argument) ─────────────────
        composable(
            route = Screen.EditExpense.route,
            arguments = listOf(
                navArgument("expenseId") { type = NavType.StringType }
            ),
            enterTransition = { enterTransition },
            exitTransition = { exitTransition },
            popEnterTransition = { popEnterTransition },
            popExitTransition = { popExitTransition }
        ) { backStackEntry ->
            val expenseId = backStackEntry.arguments?.getString("expenseId") ?: ""
            EditExpenseScreen(
                navController = navController, 
                viewModel = expenseViewModel,
                expenseId = expenseId
            )
        }
    }
}
