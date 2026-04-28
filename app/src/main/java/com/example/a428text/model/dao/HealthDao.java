package com.example.a428text.model.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.a428text.model.entity.HealthRecord;

import java.util.List;

@Dao
public interface HealthDao {

    @Insert
    long insert(HealthRecord record);

    @Query("SELECT * FROM health_records WHERE userId = :userId ORDER BY recordedAt DESC LIMIT 50")
    LiveData<List<HealthRecord>> observeRecentForUser(long userId);
}
