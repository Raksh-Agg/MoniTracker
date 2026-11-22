package com.monitracker.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Re-arms the spending-report alarms when they are wiped by the system:
 * reboot, app update, or a clock/timezone change. Without this, a phone
 * restarted after the last scheduled run would silently stop reporting.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> {
                Log.i(TAG, "Re-arming spend reports after ${intent.action}")
                SpendReports.schedule(context)
            }
        }
    }

    private companion object {
        const val TAG = "BootReceiver"
    }
}
