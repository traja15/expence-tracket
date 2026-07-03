package com.raja.expensetracker.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.raja.expensetracker.ui.backup.BackupRestoreScreen
import com.raja.expensetracker.ui.categories.CategoriesScreen
import com.raja.expensetracker.ui.expenselist.ExpenseListScreen
import com.raja.expensetracker.ui.manage.ManageExpensesScreen
import com.raja.expensetracker.ui.piechart.PieChartScreen
import com.raja.expensetracker.ui.reports.ReportsScreen

private sealed class Screen(val route: String, val labelRes: Int, val icon: ImageVector) {
    data object Expenses : Screen("expenses", R.string.nav_expenses, Icons.AutoMirrored.Filled.List)
    data object Breakdown : Screen("breakdown", R.string.nav_breakdown, Icons.Filled.PieChart)
    data object Reports : Screen("reports", R.string.nav_reports, Icons.Filled.BarChart)
    data object Categories : Screen("categories", R.string.nav_categories, Icons.AutoMirrored.Filled.Label)
}

private val bottomNavScreens = listOf(Screen.Expenses, Screen.Breakdown, Screen.Reports, Screen.Categories)
private const val ROUTE_MANAGE_EXPENSES = "manage_expenses"
private const val ROUTE_BACKUP_RESTORE = "backup_restore"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavHost(repository: ExpenseRepository) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val isTopLevel = bottomNavScreens.any { it.route == currentDestination?.route }

    Scaffold(
        topBar = {
            if (isTopLevel) {
                var menuExpanded by remember { mutableStateOf(false) }
                TopAppBar(
                    title = { Text(stringResource(R.string.app_name)) },
                    actions = {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.more_options))
                        }
                        DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_manage_expenses)) },
                                onClick = {
                                    menuExpanded = false
                                    navController.navigate(ROUTE_MANAGE_EXPENSES)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_backup_restore)) },
                                onClick = {
                                    menuExpanded = false
                                    navController.navigate(ROUTE_BACKUP_RESTORE)
                                }
                            )
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (isTopLevel) {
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
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Expenses.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Expenses.route) { ExpenseListScreen(repository) }
            composable(Screen.Breakdown.route) { PieChartScreen(repository) }
            composable(Screen.Reports.route) { ReportsScreen(repository) }
            composable(Screen.Categories.route) { CategoriesScreen(repository) }
            composable(ROUTE_MANAGE_EXPENSES) {
                ManageExpensesScreen(repository, onBack = { navController.popBackStack() })
            }
            composable(ROUTE_BACKUP_RESTORE) {
                BackupRestoreScreen(repository, onBack = { navController.popBackStack() })
            }
        }
    }
}
