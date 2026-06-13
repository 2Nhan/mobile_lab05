package com.example.lab05;

import android.Manifest;
import android.animation.ObjectAnimator;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;

import java.util.Locale;

public class MainActivity extends AppCompatActivity implements StepRepository.StepListener {
    private TextView stepsText;
    private TextView quoteText;
    private TextView progressText;
    private TextView caloriesText;
    private TextView pointsText;
    private TextView geminiText;
    private ProgressBar stepProgress;
    private TextView badge2500;
    private TextView badge5000;
    private TextView badge8000;
    private TextView badge10000;
    private StepRepository repository;
    private StepBoundService boundService;
    private boolean isBound;
    private int lastSteps;
    private final GeminiCoach geminiCoach = new GeminiCoach();

    private final ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            StepBoundService.LocalBinder binder = (StepBoundService.LocalBinder) service;
            boundService = binder.getService();
            isBound = true;
            requestBoundStats();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            isBound = false;
            boundService = null;
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        stepsText = findViewById(R.id.stepsText);
        quoteText = findViewById(R.id.quoteText);
        progressText = findViewById(R.id.progressText);
        caloriesText = findViewById(R.id.caloriesText);
        pointsText = findViewById(R.id.pointsText);
        geminiText = findViewById(R.id.geminiText);
        stepProgress = findViewById(R.id.stepProgress);
        badge2500 = findViewById(R.id.badge2500);
        badge5000 = findViewById(R.id.badge5000);
        badge8000 = findViewById(R.id.badge8000);
        badge10000 = findViewById(R.id.badge10000);
        MaterialButton refreshButton = findViewById(R.id.refreshButton);
        MaterialButton watchButton = findViewById(R.id.watchButton);

        repository = StepRepository.getInstance(this);
        repository.addListener(this);

        refreshButton.setOnClickListener(v -> {
            repository.logSimulatedSteps();
            requestBoundStats();
        });
        watchButton.setOnClickListener(v -> startActivity(new Intent(this, WatchFaceActivity.class)));

        requestNotificationsIfNeeded();
        startServices();
    }

    private void startServices() {
        ContextCompat.startForegroundService(this, new Intent(this, StepForegroundService.class));
        startService(new Intent(this, StepBackgroundService.class));
        bindService(new Intent(this, StepBoundService.class), connection, Context.BIND_AUTO_CREATE);
    }

    private void requestNotificationsIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 7);
        }
    }

    @Override
    public void onStepsChanged(int totalSteps) {
        lastSteps = totalSteps;
        int visibleSteps = Math.min(totalSteps, 10000);
        ObjectAnimator progressAnimator = ObjectAnimator.ofInt(stepProgress, "progress", stepProgress.getProgress(), visibleSteps);
        progressAnimator.setDuration(650);
        progressAnimator.setInterpolator(new OvershootInterpolator());
        progressAnimator.start();

        stepsText.setText(String.format(Locale.US, "%,d steps", totalSteps));
        int percent = Math.min(100, (int) ((totalSteps / 10000f) * 100));
        progressText.setText(percent + "% of the 10,000-step quest");
        quoteText.setText(totalSteps >= 10000 ? "Achievement unlocked: 10K Champion!" : "Every step earns XP.");
        updateBadges(totalSteps);
        new CaloriesAsyncTask(this::updateStats).execute(totalSteps);
    }

    private void updateStats(FitnessStats stats) {
        caloriesText.setText(String.format(Locale.US, "%.1f kcal", stats.calories));
        pointsText.setText(String.format(Locale.US, "%d XP", stats.points));
        geminiText.setText("Gemini coach is thinking...");
        geminiCoach.requestSuggestion(stats, message -> geminiText.setText(message));
    }

    private void updateBadges(int steps) {
        setBadge(badge2500, steps >= 2500);
        setBadge(badge5000, steps >= 5000);
        setBadge(badge8000, steps >= 8000);
        setBadge(badge10000, steps >= 10000);
        if (steps >= 2500) {
            View badge = steps >= 10000 ? badge10000 : steps >= 8000 ? badge8000 : steps >= 5000 ? badge5000 : badge2500;
            badge.animate().scaleX(1.08f).scaleY(1.08f).setDuration(180).withEndAction(() ->
                    badge.animate().scaleX(1f).scaleY(1f).setDuration(180).start()
            ).start();
        }
    }

    private void setBadge(TextView badge, boolean unlocked) {
        badge.setBackgroundResource(unlocked ? R.drawable.bg_badge_unlocked : R.drawable.bg_badge_locked);
        badge.setAlpha(unlocked ? 1f : 0.55f);
    }

    private void requestBoundStats() {
        if (isBound && boundService != null) {
            boundService.getStatsAsync(this::updateStats);
        } else {
            new CaloriesAsyncTask(this::updateStats).execute(lastSteps);
        }
    }

    @Override
    protected void onDestroy() {
        repository.removeListener(this);
        if (isBound) {
            unbindService(connection);
        }
        super.onDestroy();
    }
}
