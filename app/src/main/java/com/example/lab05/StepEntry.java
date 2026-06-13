package com.example.lab05;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "step_entries")
public class StepEntry {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public int steps;
    public long createdAt;

    public StepEntry(int steps, long createdAt) {
        this.steps = steps;
        this.createdAt = createdAt;
    }
}
