package com.example.lab05;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;

import androidx.core.app.NotificationCompat;

public class StepForegroundService extends Service implements StepRepository.StepListener {
    private static final String CHANNEL_ID = "questfit_steps";
    private static final int NOTIFICATION_ID = 2026;
    private StepRepository repository;

    @Override
    public void onCreate() {
        super.onCreate();
        createChannel();
        repository = StepRepository.getInstance(this);
        repository.addListener(this);
        startForeground(NOTIFICATION_ID, buildNotification(repository.getCachedSteps()));
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        startForeground(NOTIFICATION_ID, buildNotification(repository.getCachedSteps()));
        return START_STICKY;
    }

    @Override
    public void onStepsChanged(int totalSteps) {
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.notify(NOTIFICATION_ID, buildNotification(totalSteps));
        }
    }

    private Notification buildNotification(int steps) {
        Intent openIntent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                openIntent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
        );
        String quote = steps >= 10000
                ? "Badge unlocked. Your quest is complete!"
                : "Keep marching. The 10K gate is ahead.";

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("QuestFit: " + steps + " steps")
                .setContentText(quote)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(steps + " steps logged. " + quote))
                .setOngoing(true)
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "QuestFit step tracker",
                    NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    @Override
    public void onDestroy() {
        repository.removeListener(this);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
