package com.example.lab05;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface StepDao {
    @Insert
    void insert(StepEntry entry);

    @Query("SELECT COALESCE(SUM(steps), 0) FROM step_entries")
    int getTotalSteps();

    @Query("SELECT * FROM step_entries ORDER BY createdAt DESC LIMIT 30")
    List<StepEntry> getRecentEntries();
}
