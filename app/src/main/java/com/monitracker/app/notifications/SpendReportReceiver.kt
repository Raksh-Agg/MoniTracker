package com.monitracker.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Fired by the exact alarms at 11:00 PM (daily) and Sunday 10:00 PM (weekly).
 *
 * The next alarm is re-armed immediately from the wall clock — not from this
 * run's actual time — so a late delivery (Doze, device asleep) never shifts
 * the schedule. The report itself runs off the main thread via [goAsync].
 */
class SpendReportReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val appContext = context.applicationContext
        val daily = when (intent.action) {
            SpendReports.ACTION_DAILY -> true
            SpendReports.ACTION_WEEKLY -> false
            else -> return
        }

        // Arm the next run before touching the database: even if posting
        // fails, tomorrow's alarm is already in place.
        if (daily) SpendReports.scheduleDaily(appContext)
        else SpendReports.scheduleWeekly(appContext)

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                if (daily) SpendReports.sendDaily(appContext)
                else SpendReports.sendWeekly(appContext)
            } catch (e: Exception) {
                Log.e(TAG, "Spend report failed", e)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private companion object {
        const val TAG = "SpendReportReceiver"
    }
}
