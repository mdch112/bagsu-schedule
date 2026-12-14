package ru.bagsurb.schedule

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import androidx.compose.ui.graphics.toArgb
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

class Worker(context: Context, params: WorkerParameters) : androidx.work.Worker(context, params) {
    override fun doWork(): Result = try {
        Sync.run(applicationContext)
        Widget.refresh(applicationContext)
        flushPendingNotifications(applicationContext)
        Result.success()
    } catch (e: Exception) {
        SyncStatus.record(applicationContext, e)
        Result.failure()
    }

    companion object {
        private const val CHANNEL = "schedule_updates"

        @JvmStatic @Synchronized fun notifyScheduleChanged(context: Context, changes: Int, newSchedule: Boolean) {
            run {
                val prefs = Data.prefs(context)
                prefs.edit().putBoolean("pendingNotification", true)
                    .putInt("pendingNotificationChanges", prefs.getInt("pendingNotificationChanges", 0) + changes)
                    .putBoolean("pendingNotificationNew", prefs.getBoolean("pendingNotificationNew", false) || newSchedule).apply()
            }
            flushPendingNotifications(context)
        }

        @JvmStatic @Synchronized fun flushPendingNotifications(context: Context) {
            if (UiPreferences.quiet(context)) return
            if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
            val prefs = Data.prefs(context)
            if (!prefs.getBoolean("pendingNotification", false)) return
            val changes = prefs.getInt("pendingNotificationChanges", 0)
            val isNew = prefs.getBoolean("pendingNotificationNew", false)
            try {
                if (postScheduleNotification(context, changes, isNew)) {
                    prefs.edit().remove("pendingNotification").remove("pendingNotificationChanges")
                        .remove("pendingNotificationNew").apply()
                }
            } catch (error: RuntimeException) {
                android.util.Log.w("BagsuSync", "Notification deferred", error)
            }
        }

        private fun postScheduleNotification(context: Context, changes: Int, newSchedule: Boolean): Boolean {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return false
            if (!manager.areNotificationsEnabled()) return false
            val channel = NotificationChannel(CHANNEL, "Изменения расписания", NotificationManager.IMPORTANCE_DEFAULT)
            channel.description = "Публикация нового расписания и изменения занятий"
            manager.createNotificationChannel(channel)
            val intent = Intent(context, MainActivity::class.java).putExtra("changes", true)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            val open = PendingIntent.getActivity(context, 1, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
            val title = if (newSchedule) "Новое расписание доступно" else "Изменения в расписании"
            val body = if (newSchedule) "Расписание ОГБ-21-3 загружено." else "Обновлено занятий: $changes. Нажмите, чтобы посмотреть подробности."
            val theme = UiPreferences.settings(context)
            val reference = ThemePreferences.referencePalette(context, theme)
            val notification = Notification.Builder(context, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle(title).setContentText(body)
                .setStyle(Notification.BigTextStyle().bigText(body))
                .setColor(reference?.accent?.toArgb() ?: theme.getInt("accent", 0xffb9c5ff.toInt()))
                .setContentIntent(open).setAutoCancel(true).build()
            manager.notify(4201, notification)
            return true
        }

        @JvmStatic fun setup(c: Context) {
            val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            WorkManager.getInstance(c).enqueueUniquePeriodicWork("sync", ExistingPeriodicWorkPolicy.KEEP,
                PeriodicWorkRequest.Builder(Worker::class.java, 30, TimeUnit.MINUTES).setConstraints(constraints).build())
        }
    }
}
