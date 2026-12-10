package ru.bagsurb.schedule

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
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

        @JvmStatic fun notifyScheduleChanged(context: Context, changes: Int, newSchedule: Boolean) {
            if (UiPreferences.quiet(context) || (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)) {
                val prefs = Data.prefs(context)
                prefs.edit().putBoolean("pendingNotification", true)
                    .putInt("pendingNotificationChanges", prefs.getInt("pendingNotificationChanges", 0) + changes)
                    .putBoolean("pendingNotificationNew", prefs.getBoolean("pendingNotificationNew", false) || newSchedule).apply()
                return
            }
            postScheduleNotification(context, changes, newSchedule)
        }

        @JvmStatic fun flushPendingNotifications(context: Context) {
            if (UiPreferences.quiet(context)) return
            if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
            val prefs = Data.prefs(context)
            if (!prefs.getBoolean("pendingNotification", false)) return
            val changes = prefs.getInt("pendingNotificationChanges", 0)
            val isNew = prefs.getBoolean("pendingNotificationNew", false)
            prefs.edit().remove("pendingNotification").remove("pendingNotificationChanges").remove("pendingNotificationNew").apply()
            postScheduleNotification(context, changes, isNew)
        }

        private fun postScheduleNotification(context: Context, changes: Int, newSchedule: Boolean) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val channel = NotificationChannel(CHANNEL, "Изменения расписания", NotificationManager.IMPORTANCE_DEFAULT)
            channel.description = "Публикация нового расписания и изменения занятий"
            manager.createNotificationChannel(channel)
            val intent = Intent(context, MainActivity::class.java).putExtra("changes", true)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            val open = PendingIntent.getActivity(context, 1, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
            val title = if (newSchedule) "Новое расписание доступно" else "Изменения в расписании"
            val body = if (newSchedule) "Расписание ОГБ-21-3 загружено." else "Обновлено занятий: $changes. Нажмите, чтобы посмотреть подробности."
            val theme = context.getSharedPreferences(MainActivity::class.java.simpleName + "_preferences", Context.MODE_PRIVATE)
            val notification = Notification.Builder(context, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle(title).setContentText(body)
                .setStyle(Notification.BigTextStyle().bigText(body))
                .setColor(theme.getInt("accent", 0xffb9c5ff.toInt()))
                .setContentIntent(open).setAutoCancel(true).build()
            manager.notify(4201, notification)
        }

        @JvmStatic fun setup(c: Context) {
            val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            WorkManager.getInstance(c).enqueueUniquePeriodicWork("sync", ExistingPeriodicWorkPolicy.KEEP,
                PeriodicWorkRequest.Builder(Worker::class.java, 30, TimeUnit.MINUTES).setConstraints(constraints).build())
        }
    }
}
