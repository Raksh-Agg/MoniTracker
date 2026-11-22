package com.monitracker.app.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.WorkManager
import com.monitracker.app.MainActivity
import com.monitracker.app.R
import com.monitracker.app.data.local.db.MoniTrackerDatabase
import com.monitracker.app.data.local.db.PaymentDao
import com.monitracker.app.ui.components.formatAmount
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Scheduled spending reports:
 *  - every night at 11:00 PM — how much was spent today
 *  - every Sunday at 10:00 PM — how much was spent in the last 7 days
 *
 * These are wall-clock notifications, so they run on exact [AlarmManager]
 * alarms instead of WorkManager periodic work. Periodic work is only a
 * "not before" schedule: Doze/battery savers can run it hours late, and each
 * run re-anchors the next period to the actual execution time, so one late
 * night makes the report drift to a random time forever. Alarms are re-armed
 * from the wall clock after every delivery, and [BootReceiver] restores them
 * after a reboot or an app update.
 *
 * Sums reuse the DAO totals, which already skip excluded rows (unknown
 * senders are stored as excluded), so the notification matches the dashboard.
 */
object SpendReports {

    private const val TAG = "SpendReports"
    private const val CHANNEL_ID = "spend_reports"
    private const val DAILY_HOUR = 23     // 11:00 PM
    private const val WEEKLY_HOUR = 22    // Sunday 10:00 PM
    private const val DAILY_NOTIFICATION_ID = 1001
    private const val WEEKLY_NOTIFICATION_ID = 1002
    private const val TEST_NOTIFICATION_ID = 1003

    /** Alarm broadcast actions, handled by [SpendReportReceiver]. */
    const val ACTION_DAILY = "com.monitracker.app.notifications.DAILY_REPORT"
    const val ACTION_WEEKLY = "com.monitracker.app.notifications.WEEKLY_REPORT"

    private const val REQUEST_DAILY = 2001
    private const val REQUEST_WEEKLY = 2002

    /** Arm both reports for their next wall-clock slot. Safe to call on every
     *  app resume: re-setting an alarm just replaces it with the same trigger. */
    fun schedule(context: Context) {
        // Older builds used periodic WorkManager jobs. They drift, so cancel
        // any that are still persisted to avoid double-posting.
        val wm = WorkManager.getInstance(context)
        wm.cancelUniqueWork("daily_spend_report")
        wm.cancelUniqueWork("weekly_spend_report")

        scheduleDaily(context)
        scheduleWeekly(context)
    }

    fun scheduleDaily(context: Context) = setAlarm(
        context, ACTION_DAILY, REQUEST_DAILY, nextDailyTrigger()
    )

    fun scheduleWeekly(context: Context) = setAlarm(
        context, ACTION_WEEKLY, REQUEST_WEEKLY, nextWeeklyTrigger()
    )

    /** Whether the OS lets this app fire exact alarms. Android 12+ gates this
     *  behind the user-visible "Alarms & reminders" access. */
    fun canScheduleExact(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < 31) return true
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return am.canScheduleExactAlarms()
    }

    private fun setAlarm(context: Context, action: String, requestCode: Int, triggerAt: Long) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            Intent(context, SpendReportReceiver::class.java).setAction(action),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try {
            if (canScheduleExact(context)) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            } else {
                // No exact-alarm access: the OS still delivers this near the
                // requested time. Late is better than never.
                Log.w(TAG, "Exact alarms blocked; $action may arrive late")
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            }
        } catch (e: SecurityException) {
            Log.w(TAG, "Exact alarm rejected; falling back to inexact", e)
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
        Log.i(TAG, "Armed $action for ${java.time.Instant.ofEpochMilli(triggerAt)}")
    }

    /** Epoch millis of the next 11:00 PM local time. */
    fun nextDailyTrigger(zone: ZoneId = ZoneId.systemDefault()): Long {
        val now = ZonedDateTime.now(zone)
        var next = now.toLocalDate().atTime(DAILY_HOUR, 0).atZone(zone)
        if (!next.isAfter(now)) next = next.plusDays(1)
        return next.toInstant().toEpochMilli()
    }

    /** Epoch millis of the next Sunday 10:00 PM local time. */
    fun nextWeeklyTrigger(zone: ZoneId = ZoneId.systemDefault()): Long {
        val now = ZonedDateTime.now(zone)
        var next = now.toLocalDate().atTime(WEEKLY_HOUR, 0).atZone(zone)
        while (next.dayOfWeek != DayOfWeek.SUNDAY || !next.isAfter(now)) {
            next = next.plusDays(1)
        }
        return next.toInstant().toEpochMilli()
    }

    /** Tap target: open the app on the Transactions tab. */
    private fun contentIntent(context: Context, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_OPEN_TAB, "transactions")
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /** Build + post the report notification. Returns false when the user has
     *  not granted POST_NOTIFICATIONS, so callers can report accurately. */
    private fun post(context: Context, title: String, body: String, notificationId: Int): Boolean {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) return false

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        // Notification channels exist since API 26; minSdk is 30.
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID, "Spending reports", NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Daily and weekly spending summaries" }
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(contentIntent(context, notificationId))
            .setAutoCancel(true)
            .build()
        try {
            // Stable id per report: today's notification replaces yesterday's
            // instead of stacking a new one every day.
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            return true
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS revoked between check and notify.
            return false
        }
    }

    /** Calendar day the daily report should cover. If Doze delayed the 11 PM
     *  alarm past midnight, still report the day the notification was meant
     *  for instead of the brand-new (empty) day. */
    private fun reportDay(zone: ZoneId): LocalDate {
        val now = ZonedDateTime.now(zone)
        return if (now.hour >= DAILY_HOUR) now.toLocalDate()
        else now.toLocalDate().minusDays(1)
    }

    private suspend fun debitBetween(dao: PaymentDao, from: Long, to: Long): Double =
        dao.getTotalDebit(from, to) ?: 0.0

    /** Total debits since the 1st of the month containing [reference] (same
     *  filters as the dashboard: excluded rows never count). */
    private suspend fun monthDebit(
        zone: ZoneId,
        dao: PaymentDao,
        reference: LocalDate = LocalDate.now(zone)
    ): Double {
        val from = reference.withDayOfMonth(1)
            .atStartOfDay(zone).toInstant().toEpochMilli()
        val to = reference.plusDays(1)
            .atStartOfDay(zone).toInstant().toEpochMilli() - 1
        return debitBetween(dao, from, to)
    }

    /** Post the daily report immediately — used by the Settings test button.
     *  Returns false when notifications are blocked by the system. */
    suspend fun sendDailyNow(context: Context): Boolean {
        val zone = ZoneId.systemDefault()
        val day = LocalDate.now(zone)
        val from = day.atStartOfDay(zone).toInstant().toEpochMilli()
        val to = day.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1
        val dao = MoniTrackerDatabase.getInstance(context).paymentDao()
        val debit = debitBetween(dao, from, to)
        Log.i(TAG, "Test daily report for $day: debit=$debit")
        return post(
            context,
            formatAmount(debit),
            "Spent today. This month so far: ${formatAmount(monthDebit(zone, dao))}.",
            TEST_NOTIFICATION_ID
        )
    }

    /** Post today's spend report — fired by [SpendReportReceiver] at 11 PM. */
    suspend fun sendDaily(context: Context) {
        val zone = ZoneId.systemDefault()
        val day = reportDay(zone)
        val from = day.atStartOfDay(zone).toInstant().toEpochMilli()
        val to = day.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1
        val dao = MoniTrackerDatabase.getInstance(context).paymentDao()
        val todayDebit = debitBetween(dao, from, to)
        val month = monthDebit(zone, dao, day)
        Log.i(TAG, "Daily report for $day: debit=$todayDebit, month=$month")
        post(
            // Header = the headline number: today's spend.
            context,
            formatAmount(todayDebit),
            "Spent today. This month so far: ${formatAmount(month)}.",
            DAILY_NOTIFICATION_ID
        )
    }

    /** Post the last-7-days report — fired by [SpendReportReceiver] on Sunday 10 PM. */
    suspend fun sendWeekly(context: Context) {
        val zone = ZoneId.systemDefault()
        val to = ZonedDateTime.now(zone).toInstant().toEpochMilli()
        val from = LocalDate.now(zone).minusDays(7)
            .atStartOfDay(zone).toInstant().toEpochMilli()
        val dao = MoniTrackerDatabase.getInstance(context).paymentDao()
        val weekDebit = debitBetween(dao, from, to)
        val month = monthDebit(zone, dao)
        Log.i(TAG, "Weekly report: debit=$weekDebit, month=$month")
        post(
            // Header = the headline number: this week's spend.
            context,
            formatAmount(weekDebit),
            "Spent this week (last 7 days). This month so far: ${formatAmount(month)}.",
            WEEKLY_NOTIFICATION_ID
        )
    }
}
