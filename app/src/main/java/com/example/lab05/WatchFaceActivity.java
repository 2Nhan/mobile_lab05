package com.example.lab05;

import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class WatchFaceActivity extends AppCompatActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_watch_face);

        ProgressBar watchProgress = findViewById(R.id.watchProgress);
        TextView stepsText = findViewById(R.id.watchStepsText);
        TextView badgeText = findViewById(R.id.watchBadgeText);

        int steps = WearSyncManager.getLastSteps();
        watchProgress.setProgress(Math.min(steps, 10000));
        stepsText.setText(String.format(Locale.US, "%,d", steps));
        badgeText.setText(WearSyncManager.getLastBadge());
    }
}
