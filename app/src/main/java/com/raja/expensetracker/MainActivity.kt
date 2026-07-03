package com.raja.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.raja.expensetracker.ui.navigation.AppNavHost
import com.raja.expensetracker.ui.permissions.PermissionGate
import com.raja.expensetracker.ui.theme.ExpenseTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = (application as ExpenseTrackerApp).repository

        setContent {
            ExpenseTrackerTheme {
                PermissionGate {
                    AppNavHost(repository = repository)
                }
            }
        }
    }
}
