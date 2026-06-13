package com.example.lab05;

import android.os.AsyncTask;

public class CaloriesAsyncTask extends AsyncTask<Integer, Void, FitnessStats> {
    public interface Callback {
        void onStatsReady(FitnessStats stats);
    }

    private final Callback callback;

    public CaloriesAsyncTask(Callback callback) {
        this.callback = callback;
    }

    @Override
    protected FitnessStats doInBackground(Integer... values) {
        int steps = values.length == 0 ? 0 : values[0];
        double calories = steps * 0.04;
        int points = steps / 100;
        return new FitnessStats(steps, calories, points);
    }

    @Override
    protected void onPostExecute(FitnessStats stats) {
        if (callback != null) {
            callback.onStatsReady(stats);
        }
    }
}
