package com.expensetracker.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.expensetracker.app.navigation.ExpenseTrackerApp

class MainActivity : FragmentActivity() {
    companion object {
        const val ACTION_OPEN_ADD_EXPENSE = "com.expensetracker.app.action.OPEN_ADD_EXPENSE"
        const val ACTION_OPEN_EDIT_EXPENSE = "com.expensetracker.app.action.OPEN_EDIT_EXPENSE"
        const val EXTRA_EXPENSE_ID = "expense_id"
        private const val SMS_PERMISSION_REQUEST = 2101
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        preferHighestSupportedRefreshRate()
        requestSmsPermissionIfNeeded()
        setContent { ExpenseTrackerApp() }
    }

    /**
     * Ask Android for the panel's highest supported refresh rate. The system may still
     * lower it for battery, thermal, or user display settings; this is a preference, not
     * a guarantee that every frame will render at 90/120/144 Hz.
     */
    @Suppress("DEPRECATION")
    private fun preferHighestSupportedRefreshRate() {
        val display = windowManager.defaultDisplay
        val preferredRate = display.supportedModes.maxOfOrNull { it.refreshRate }
            ?: display.refreshRate
        window.attributes = window.attributes.apply {
            preferredRefreshRate = preferredRate
        }
    }

    private fun requestSmsPermissionIfNeeded() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECEIVE_SMS), SMS_PERMISSION_REQUEST)
        }
    }
}
