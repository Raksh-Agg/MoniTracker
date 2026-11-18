package com.monitracker.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.monitracker.app.data.local.db.MoniTrackerDatabase
import com.monitracker.app.data.sms.SmsInboxScanner
import com.monitracker.app.data.sms.SmsProcessor
import com.monitracker.app.notifications.SpendReports
import com.monitracker.app.ui.navigation.MoniTrackerApp
import com.monitracker.app.ui.theme.MoniTrackerTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private var scanTriggered = false

    private val smsPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) scanPastMessages()
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* spend reports simply don't post if denied */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MoniTrackerTheme {
                MoniTrackerApp()
            }
        }
        // Daily (11 PM) + weekly (Sun 10 PM) spending reports. KEEP keeps the
        // schedule across relaunches; WorkManager persists across reboots.
        SpendReports.schedule(this)
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    override fun onResume() {
        super.onResume()
        if (!scanTriggered) {
            scanTriggered = true
            val hasPermission = ContextCompat.checkSelfPermission(
                this, Manifest.permission.READ_SMS
            ) == PackageManager.PERMISSION_GRANTED

            if (hasPermission) {
                scanPastMessages()
            } else {
                smsPermissionLauncher.launch(Manifest.permission.READ_SMS)
            }
        }
    }

    private fun scanPastMessages() {
        lifecycleScope.launch {
            try {
                val dao = MoniTrackerDatabase.getInstance(applicationContext).paymentDao()
                if (dao.countAll() == 0) {
                    // First run only: populate the ledger from the inbox.
                    val stats = SmsInboxScanner(applicationContext).scanAll()
                    Log.i("MainActivity", "Scan result: $stats")
                    Toast.makeText(this@MainActivity, "Scanned $stats", Toast.LENGTH_LONG).show()
                } else {
                    // Not a rescan — just maintenance: remove duplicate rows
                    // left behind by older builds (single fast SQL, no SMS
                    // provider access), then move legacy notes-JSON metadata
                    // into its real columns (no-ops once done).
                    dao.dedupeBySmsRawHash()
                    dao.excludeUnknownSenders()
                    SmsProcessor(applicationContext).backfillFromNotes()
                }
            } catch (e: Exception) {
                Log.e("MainActivity", "Inbox scan failed", e)
            }
        }
    }
}
