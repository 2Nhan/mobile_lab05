package com.example.lab05;

import android.app.Service;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

public class StepBackgroundService extends Service {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private StepRepository repository;

    private final Runnable logger = new Runnable() {
        @Override
        public void run() {
            repository.logSimulatedSteps();
            handler.postDelayed(this, 5000);
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        repository = StepRepository.getInstance(this);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        handler.removeCallbacks(logger);
        handler.post(logger);
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(logger);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
