package ru.bagsurb.schedule;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import java.util.concurrent.TimeUnit;

public class Worker extends androidx.work.Worker {
    private static final String CHANNEL = "schedule_updates";

    public Worker(Context c, androidx.work.WorkerParameters p) { super(c, p); }

    @Override public Result doWork() {
        try {
            Sync.run(getApplicationContext());
            Widget.refresh(getApplicationContext());
            return Result.success();
        } catch (Exception e) {
            Data.prefs(getApplicationContext()).edit().putString("status", "Ошибка обновления: " + e.getMessage()).apply();
            return Result.failure();
        }
    }

    static void notifyScheduleChanged(Context context, int changes, boolean newSchedule) {
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            Data.prefs(context).edit().putBoolean("pendingNotification", true)
                    .putInt("pendingNotificationChanges", Data.prefs(context).getInt("pendingNotificationChanges", 0) + changes)
                    .putBoolean("pendingNotificationNew", Data.prefs(context).getBoolean("pendingNotificationNew", false) || newSchedule).apply();
            return;
        }
        postScheduleNotification(context, changes, newSchedule);
    }

    static void flushPendingNotifications(Context context) {
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) return;
        SharedPreferences prefs = Data.prefs(context);
        if (!prefs.getBoolean("pendingNotification", false)) return;
        int changes = prefs.getInt("pendingNotificationChanges", 0);
        boolean isNew = prefs.getBoolean("pendingNotificationNew", false);
        prefs.edit().remove("pendingNotification").remove("pendingNotificationChanges").remove("pendingNotificationNew").apply();
        postScheduleNotification(context, changes, isNew);
    }

    private static void postScheduleNotification(Context context, int changes, boolean newSchedule) {
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) return;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(CHANNEL, "Изменения расписания", NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("Публикация нового расписания и изменения занятий");
            manager.createNotificationChannel(channel);
        }
        Intent intent = new Intent(context, MainActivity.class).putExtra("changes", true)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent open = PendingIntent.getActivity(context, 1, intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        String title = newSchedule ? "Новое расписание доступно" : "Изменения в расписании";
        String body = newSchedule ? "Расписание ОГБ-21-3 загружено." : "Обновлено занятий: " + changes + ". Нажмите, чтобы посмотреть подробности.";
        SharedPreferences theme = context.getSharedPreferences(MainActivity.class.getSimpleName() + "_preferences", Context.MODE_PRIVATE);
        Notification notification = new Notification.Builder(context, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle(title).setContentText(body)
                .setStyle(new Notification.BigTextStyle().bigText(body))
                .setColor(theme.getInt("accent", 0xffb9c5ff))
                .setContentIntent(open).setAutoCancel(true).build();
        manager.notify(4201, notification);
    }

    static void setup(Context c) {
        Constraints constraints = new Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build();
        WorkManager.getInstance(c).enqueueUniquePeriodicWork("sync", ExistingPeriodicWorkPolicy.KEEP,
                new PeriodicWorkRequest.Builder(Worker.class, 30, TimeUnit.MINUTES).setConstraints(constraints).build());
    }
}
