package com.raja.expensetracker.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.raja.expensetracker.R
import com.raja.expensetracker.data.ExpenseRepository
import com.raja.expensetracker.ui.categories.CategoriesScreen
import com.raja.expensetracker.ui.expenselist.ExpenseListScreen
import com.raja.expensetracker.ui.piechart.PieChartScreen

private sealed class Screen(val route: String, val labelRes: Int, val icon: ImageVector) {
    data object Expenses : Screen("expenses", R.string.nav_expenses, Icons.AutoMirrored.Filled.List)
    data object Breakdown : Screen("breakdown", R.string.nav_breakdown, Icons.Filled.PieChart)
    data object Categories : Screen("categories", R.string.nav_categories, Icons.AutoMirrored.Filled.Label)
}

private val bottomNavScreens = listOf(Screen.Expenses, Screen.Breakdown, Screen.Categories)

@Composable
fun AppNavHost(repository: ExpenseRepository) {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = backStackEntry?.destination

            NavigationBar {
                bottomNavScreens.forEach { screen ->
                    val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                    val label = stringResource(screen.labelRes)
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(imageVector = screen.icon, contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Expenses.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Expenses.route) { ExpenseListScreen(repository) }
            composable(Screen.Breakdown.route) { PieChartScreen(repository) }
            composable(Screen.Categories.route) { CategoriesScreen(repository) }
        }
    }
}
