package com.example.lab05;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.OutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GeminiCoach {
    public interface Callback {
        void onResult(String message);
    }

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public void requestSuggestion(FitnessStats stats, Callback callback) {
        String key = BuildConfig.GEMINI_API_KEY;
        if (key == null || key.trim().isEmpty()) {
            callback.onResult(fallback(stats));
            return;
        }

        executor.execute(() -> {
            String result;
            try {
                result = callGemini(key, stats);
            } catch (Exception ex) {
                result = fallback(stats);
            }
            String finalResult = result;
            mainHandler.post(() -> callback.onResult(finalResult));
        });
    }

    private String callGemini(String key, FitnessStats stats) throws Exception {
        URL url = new URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=" + key);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setDoOutput(true);

        String prompt = "Create one concise fitness suggestion and one encouragement for a student fitness tracker. "
                + "Steps: " + stats.steps
                + ", calories: " + String.format("%.1f", stats.calories)
                + ", points: " + stats.points
                + ". Mention the next 10000 step goal.";

        JSONObject textPart = new JSONObject().put("text", prompt);
        JSONObject content = new JSONObject().put("parts", new JSONArray().put(textPart));
        JSONObject body = new JSONObject().put("contents", new JSONArray().put(content));

        try (OutputStream os = connection.getOutputStream()) {
            os.write(body.toString().getBytes(StandardCharsets.UTF_8));
        }

        StringBuilder response = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
        }

        JSONObject json = new JSONObject(response.toString());
        return json.getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")
                .trim();
    }

    private String fallback(FitnessStats stats) {
        int remaining = Math.max(0, 10000 - stats.steps);
        if (stats.steps >= 10000) {
            return "Gemini Coach: Quest complete! Take a relaxed cooldown walk and stretch for 8 minutes. You earned "
                    + stats.points + " XP today.";
        }
        return "Gemini Coach: Try a 20-min brisk walk to add more steps. You're at "
                + stats.steps + " steps, " + String.format("%.1f", stats.calories)
                + " kcal, and " + stats.points + " XP. Only " + remaining + " steps to the 10,000-step badge.";
    }
}
