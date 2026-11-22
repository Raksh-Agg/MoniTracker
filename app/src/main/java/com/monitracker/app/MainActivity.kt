package com.monitracker.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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

    companion object {
        /** Notification payload: which bottom tab to open on tap. */
        const val EXTRA_OPEN_TAB = "open_tab"

        private val SMS_PERMISSIONS = arrayOf(
            Manifest.permission.READ_SMS,
            // READ_SMS alone does not grant this on Android 8+ — without
            // RECEIVE_SMS the SMS_RECEIVED broadcast never reaches the app.
            Manifest.permission.RECEIVE_SMS
        )
    }

    private var scanTriggered = false
    private var notificationAsked = false

    /** Set when the app is opened by tapping a spend-report notification. */
    private var openTab by mutableStateOf<String?>(null)

    private val smsPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val readGranted = grants[Manifest.permission.READ_SMS] == true || hasReadSms()
        if (!scanTriggered && readGranted) {
            scanTriggered = true
            scanPastMessages()
        }
        requestNotificationPermissionIfNeeded()
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* spend reports simply don't post if denied */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        openTab = intent?.getStringExtra(EXTRA_OPEN_TAB)
        // Consume the extra so a configuration change (rotation) doesn't
        // re-trigger the jump to the Transactions tab.
        intent?.removeExtra(EXTRA_OPEN_TAB)

        setContent {
            MoniTrackerTheme {
                MoniTrackerApp(
                    openTab = openTab,
                    onTabOpened = { openTab = null }
                )
            }
        }
        // Daily (11 PM) + weekly (Sun 10 PM) spending reports. KEEP keeps the
        // schedule across relaunches; WorkManager persists across reboots.
        SpendReports.schedule(this)
    }

    /** Notification taps arrive here when the activity is already running. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra(EXTRA_OPEN_TAB)?.let {
            openTab = it
            intent.removeExtra(EXTRA_OPEN_TAB)
        }
    }

    override fun onResume() {
        super.onResume()
        if (!scanTriggered) {
            scanTriggered = true
            if (hasReadSms()) {
                scanPastMessages()
            }
            // Ask for both SMS permissions: READ_SMS for the inbox scan and
            // RECEIVE_SMS for live SMS_RECEIVED broadcasts (auto-capture).
            if (!hasReadSms() || !hasReceiveSms()) {
                smsPermissionLauncher.launch(SMS_PERMISSIONS)
                return
            }
        }
        requestNotificationPermissionIfNeeded()
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (notificationAsked) return
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationAsked = true
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun hasReadSms(): Boolean = ContextCompat.checkSelfPermission(
        this, Manifest.permission.READ_SMS
    ) == PackageManager.PERMISSION_GRANTED

    private fun hasReceiveSms(): Boolean = ContextCompat.checkSelfPermission(
        this, Manifest.permission.RECEIVE_SMS
    ) == PackageManager.PERMISSION_GRANTED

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
