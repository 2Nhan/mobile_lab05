package com.example.lab05;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class StepRepository {
    public interface StepListener {
        void onStepsChanged(int totalSteps);
    }

    private static volatile StepRepository instance;
    private final StepDao stepDao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final List<StepListener> listeners = new ArrayList<>();
    private final Random random = new Random();
    private int cachedSteps;

    private StepRepository(Context context) {
        stepDao = AppDatabase.getInstance(context).stepDao();
        refresh();
    }

    public static StepRepository getInstance(Context context) {
        if (instance == null) {
            synchronized (StepRepository.class) {
                if (instance == null) {
                    instance = new StepRepository(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    public void addListener(StepListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
            listener.onStepsChanged(cachedSteps);
        }
    }

    public void removeListener(StepListener listener) {
        listeners.remove(listener);
    }

    public int getCachedSteps() {
        return cachedSteps;
    }

    public void logSimulatedSteps() {
        int delta = 80 + random.nextInt(221);
        executor.execute(() -> {
            stepDao.insert(new StepEntry(delta, System.currentTimeMillis()));
            int total = stepDao.getTotalSteps();
            mainHandler.post(() -> publish(total));
        });
    }

    public void refresh() {
        executor.execute(() -> {
            int total = stepDao.getTotalSteps();
            mainHandler.post(() -> publish(total));
        });
    }

    private void publish(int total) {
        cachedSteps = total;
        WearSyncManager.sync(total);
        for (StepListener listener : new ArrayList<>(listeners)) {
            listener.onStepsChanged(total);
        }
    }
}
