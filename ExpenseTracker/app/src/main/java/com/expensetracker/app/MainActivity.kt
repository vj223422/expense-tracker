package com.expensetracker.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import com.expensetracker.app.navigation.ExpenseTrackerApp

class MainActivity : FragmentActivity() {
    companion object {
        const val ACTION_OPEN_ADD_EXPENSE = "com.expensetracker.app.action.OPEN_ADD_EXPENSE"
        const val ACTION_OPEN_EDIT_EXPENSE = "com.expensetracker.app.action.OPEN_EDIT_EXPENSE"
        const val EXTRA_EXPENSE_ID = "expense_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { ExpenseTrackerApp() }
    }
}
