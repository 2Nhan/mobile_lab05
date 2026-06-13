package com.example.lab05;

public class WearSyncManager {
    private static int lastSteps;
    private static String lastBadge = "No badge yet";

    private WearSyncManager() {
    }

    public static void sync(int steps) {
        lastSteps = steps;
        if (steps >= 10000) {
            lastBadge = "Legend 10K";
        } else if (steps >= 8000) {
            lastBadge = "Hero 8K";
        } else if (steps >= 5000) {
            lastBadge = "Ranger 5K";
        } else if (steps >= 2500) {
            lastBadge = "Scout 2.5K";
        } else {
            lastBadge = "No badge yet";
        }
    }

    public static int getLastSteps() {
        return lastSteps;
    }

    public static String getLastBadge() {
        return lastBadge;
    }
}
