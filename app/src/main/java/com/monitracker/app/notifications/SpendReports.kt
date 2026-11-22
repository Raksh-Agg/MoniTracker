package com.monitracker.app.notifications

import android.Manifest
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
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.monitracker.app.MainActivity
import com.monitracker.app.R
import com.monitracker.app.data.local.db.MoniTrackerDatabase
import com.monitracker.app.data.local.db.PaymentDao
import com.monitracker.app.ui.components.formatAmount
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

/**
 * Scheduled spending reports:
 *  - every night at 11:00 PM — how much was spent today
 *  - every Sunday at 10:00 PM — how much was spent in the last 7 days
 *
 * Sums reuse the DAO totals, which already skip excluded rows (unknown
 * senders are stored as excluded), so the notification matches the dashboard.
 */
object SpendReports {

    private const val TAG = "SpendReports"
    private const val CHANNEL_ID = "spend_reports"
    private const val DAILY_WORK = "daily_spend_report"
    private const val WEEKLY_WORK = "weekly_spend_report"
    private const val DAILY_HOUR = 23     // 11:00 PM
    private const val WEEKLY_HOUR = 22    // Sunday 10:00 PM
    private const val DAILY_NOTIFICATION_ID = 1001
    private const val WEEKLY_NOTIFICATION_ID = 1002
    private const val TEST_NOTIFICATION_ID = 1003

    /** Enqueue both reports. KEEP keeps the existing schedule on relaunches. */
    fun schedule(context: Context) {
        val wm = WorkManager.getInstance(context)
        wm.enqueueUniquePeriodicWork(
            DAILY_WORK, ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<DailySpendWorker>(24, TimeUnit.HOURS)
                .setInitialDelay(minutesUntil(DAILY_HOUR), TimeUnit.MINUTES)
                .build()
        )
        wm.enqueueUniquePeriodicWork(
            WEEKLY_WORK, ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<WeeklySpendWorker>(7, TimeUnit.DAYS)
                .setInitialDelay(minutesUntilNextSunday(WEEKLY_HOUR), TimeUnit.MINUTES)
                .build()
        )
    }

    /** Minutes until the next occurrence of [hour]:00 local time. */
    private fun minutesUntil(hour: Int): Long {
        val zone = ZoneId.systemDefault()
        val now = ZonedDateTime.now(zone)
        var next = now.toLocalDate().atTime(hour, 0).atZone(zone)
        if (!next.isAfter(now)) next = next.plusDays(1)
        return Duration.between(now, next).toMinutes().coerceAtLeast(1)
    }

    /** Minutes until the next [hour]:00 that falls on a Sunday. */
    private fun minutesUntilNextSunday(hour: Int): Long {
        val zone = ZoneId.systemDefault()
        val now = ZonedDateTime.now(zone)
        var next = now.toLocalDate().atTime(hour, 0).atZone(zone)
        while (next.dayOfWeek != DayOfWeek.SUNDAY || !next.isAfter(now)) {
            next = next.plusDays(1)
        }
        return Duration.between(now, next).toMinutes().coerceAtLeast(1)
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
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID, "Spending reports", NotificationManager.IMPORTANCE_DEFAULT
                ).apply { description = "Daily and weekly spending summaries" }
            )
        }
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
     *  worker past midnight, still report the day the notification was meant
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

    abstract class SpendWorker(
        context: Context,
        params: WorkerParameters
    ) : CoroutineWorker(context, params) {

        protected val dao = MoniTrackerDatabase.getInstance(applicationContext).paymentDao()

        protected fun notifyReport(title: String, body: String, notificationId: Int) =
            post(applicationContext, title, body, notificationId)
    }

    class DailySpendWorker(
        context: Context,
        params: WorkerParameters
    ) : SpendWorker(context, params) {
        override suspend fun doWork(): Result {
            val zone = ZoneId.systemDefault()
            val day = reportDay(zone)
            val from = day.atStartOfDay(zone).toInstant().toEpochMilli()
            val to = day.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1
            val todayDebit = debitBetween(dao, from, to)
            val month = monthDebit(zone, dao, day)
            Log.i(TAG, "Daily report for $day: debit=$todayDebit, month=$month")
            notifyReport(
                // Header = the headline number: today's spend.
                formatAmount(todayDebit),
                "Spent today. This month so far: ${formatAmount(month)}.",
                DAILY_NOTIFICATION_ID
            )
            return Result.success()
        }
    }

    class WeeklySpendWorker(
        context: Context,
        params: WorkerParameters
    ) : SpendWorker(context, params) {
        override suspend fun doWork(): Result {
            val zone = ZoneId.systemDefault()
            val to = ZonedDateTime.now(zone).toInstant().toEpochMilli()
            val from = LocalDate.now(zone).minusDays(7)
                .atStartOfDay(zone).toInstant().toEpochMilli()
            val weekDebit = debitBetween(dao, from, to)
            val month = monthDebit(zone, dao)
            Log.i(TAG, "Weekly report: debit=$weekDebit, month=$month")
            notifyReport(
                // Header = the headline number: this week's spend.
                formatAmount(weekDebit),
                "Spent this week (last 7 days). This month so far: ${formatAmount(month)}.",
                WEEKLY_NOTIFICATION_ID
            )
            return Result.success()
        }
    }
}
