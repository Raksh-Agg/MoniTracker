package com.monitracker.app.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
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
 * Sums reuse the DAO totals, which already skip excluded and
 * unknown-sender rows, so the notification matches the dashboard.
 */
object SpendReports {

    private const val CHANNEL_ID = "spend_reports"
    private const val DAILY_WORK = "daily_spend_report"
    private const val WEEKLY_WORK = "weekly_spend_report"
    private const val DAILY_HOUR = 23     // 11:00 PM
    private const val WEEKLY_HOUR = 22    // Sunday 10:00 PM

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

    /** Build + post the report notification (no-op without permission). */
    private fun post(context: Context, title: String, body: String) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) return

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
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(title.hashCode(), notification)
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS revoked between check and notify — ignore.
        }
    }

    /** Debit total + transaction count in [from, to] (excluded rows skipped). */
    abstract class SpendWorker(
        context: Context,
        params: WorkerParameters
    ) : CoroutineWorker(context, params) {

        protected val dao = MoniTrackerDatabase.getInstance(applicationContext).paymentDao()

        protected fun notifyReport(title: String, body: String) =
            post(applicationContext, title, body)
    }

    class DailySpendWorker(
        context: Context,
        params: WorkerParameters
    ) : SpendWorker(context, params) {
        override suspend fun doWork(): Result {
            val zone = ZoneId.systemDefault()
            val today = LocalDate.now(zone)
            val from = today.atStartOfDay(zone).toInstant().toEpochMilli()
            val to = today.atTime(23, 59, 59).atZone(zone).toInstant().toEpochMilli()
            val todayDebit = dao.getTotalDebit(from, to) ?: 0.0
            notifyReport(
                // Header = the headline number: today's spend.
                formatAmount(todayDebit),
                "Spent today. This month so far: ${formatAmount(monthDebit(zone, dao))}."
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
            val weekDebit = dao.getTotalDebit(from, to) ?: 0.0
            notifyReport(
                // Header = the headline number: this week's spend.
                formatAmount(weekDebit),
                "Spent this week (last 7 days). This month so far: " +
                    "${formatAmount(monthDebit(zone, dao))}."
            )
            return Result.success()
        }
    }

    /** Total debits since the 1st of the current month (excluded and
     *  unknown-sender rows skipped, same as the dashboard). */
    private suspend fun monthDebit(zone: ZoneId, dao: PaymentDao): Double {
        val from = LocalDate.now(zone).withDayOfMonth(1)
            .atStartOfDay(zone).toInstant().toEpochMilli()
        val to = ZonedDateTime.now(zone).toInstant().toEpochMilli()
        return dao.getTotalDebit(from, to) ?: 0.0
    }
}
