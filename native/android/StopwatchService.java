package com.tasks.amoled;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.os.SystemClock;
import androidx.core.app.NotificationCompat;

public class StopwatchService extends Service {
    public static final String CHANNEL_ID = "tasks_stopwatch_channel";
    public static final int NOTIFICATION_ID = 4401;

    public static final String ACTION_START = "com.tasks.amoled.SW_START";
    public static final String ACTION_PAUSE = "com.tasks.amoled.SW_PAUSE";
    public static final String ACTION_RESUME = "com.tasks.amoled.SW_RESUME";
    public static final String ACTION_STOP = "com.tasks.amoled.SW_STOP";

    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_ELAPSED_SEC = "elapsedSec";
    public static final String EXTRA_FROM_NOTIFICATION = "fromNotification";

    private String currentTitle = "Focus Timer";
    private long elapsedBeforeSec = 0;
    private boolean isRunning = false;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) return START_NOT_STICKY;
        String action = intent.getAction();
        boolean fromNotif = intent.getBooleanExtra(EXTRA_FROM_NOTIFICATION, false);

        if (intent.hasExtra(EXTRA_TITLE)) {
            String t = intent.getStringExtra(EXTRA_TITLE);
            if (t != null && !t.isEmpty()) currentTitle = t;
        }
        if (intent.hasExtra(EXTRA_ELAPSED_SEC)) {
            elapsedBeforeSec = Math.max(0, intent.getLongExtra(EXTRA_ELAPSED_SEC, 0));
        }

        if (ACTION_STOP.equals(action)) {
            if (fromNotif) StopwatchServicePlugin.emitAction("stop");
            stopForeground(STOP_FOREGROUND_REMOVE);
            stopSelf();
            return START_NOT_STICKY;
        }

        if (ACTION_PAUSE.equals(action)) {
            isRunning = false;
            if (fromNotif) StopwatchServicePlugin.emitAction("pause");
            Notification n = buildNotification();
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null) nm.notify(NOTIFICATION_ID, n);
            return START_STICKY;
        }

        if (ACTION_START.equals(action) || ACTION_RESUME.equals(action)) {
            isRunning = true;
            if (fromNotif) StopwatchServicePlugin.emitAction("resume");
            startForeground(NOTIFICATION_ID, buildNotification());
            return START_STICKY;
        }

        return START_NOT_STICKY;
    }

    private Notification buildNotification() {
        Intent openApp = new Intent(this, MainActivity.class);
        openApp.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent contentIntent = PendingIntent.getActivity(
                this, 0, openApp, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Intent toggleIntent = new Intent(this, StopwatchService.class);
        toggleIntent.setAction(isRunning ? ACTION_PAUSE : ACTION_RESUME);
        toggleIntent.putExtra(EXTRA_TITLE, currentTitle);
        toggleIntent.putExtra(EXTRA_ELAPSED_SEC, elapsedBeforeSec);
        toggleIntent.putExtra(EXTRA_FROM_NOTIFICATION, true);
        PendingIntent togglePi = PendingIntent.getService(
                this, 1, toggleIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Intent stopIntent = new Intent(this, StopwatchService.class);
        stopIntent.setAction(ACTION_STOP);
        stopIntent.putExtra(EXTRA_FROM_NOTIFICATION, true);
        PendingIntent stopPi = PendingIntent.getService(
                this, 2, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_tasks)
                .setContentTitle(currentTitle)
                .setContentText(isRunning ? "Focus timer running" : "Paused")
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setCategory(NotificationCompat.CATEGORY_STOPWATCH)
                .setContentIntent(contentIntent)
                .addAction(0, isRunning ? "Pause" : "Resume", togglePi)
                .addAction(0, "Stop", stopPi);

        if (isRunning) {
            long baseMs = SystemClock.elapsedRealtime() - (elapsedBeforeSec * 1000L);
            builder.setWhen(System.currentTimeMillis() - (elapsedBeforeSec * 1000L));
            builder.setUsesChronometer(true);
            builder.setShowWhen(true);
        } else {
            builder.setUsesChronometer(false);
            builder.setShowWhen(false);
        }

        return builder.build();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Active Stopwatch",
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Ongoing focus timer with Pause and Stop controls");
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
