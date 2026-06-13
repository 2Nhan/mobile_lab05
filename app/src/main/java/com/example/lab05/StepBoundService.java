package com.example.lab05;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;

public class StepBoundService extends Service {
    public interface StatsCallback {
        void onStats(FitnessStats stats);
    }

    private final IBinder binder = new LocalBinder();
    private StepRepository repository;

    public class LocalBinder extends Binder {
        StepBoundService getService() {
            return StepBoundService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        repository = StepRepository.getInstance(this);
    }

    public void getStatsAsync(StatsCallback callback) {
        repository.refresh();
        new CaloriesAsyncTask(callback::onStats).execute(repository.getCachedSteps());
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }
}
