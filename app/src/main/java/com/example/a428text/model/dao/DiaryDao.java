package com.example.a428text.model.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.a428text.model.entity.DiaryEntry;

import java.util.List;

@Dao
public interface DiaryDao {

    @Insert
    long insert(DiaryEntry entry);

    @Delete
    void delete(DiaryEntry entry);

    @Query("SELECT * FROM diary_entries WHERE userId = :userId ORDER BY createdAt DESC")
    LiveData<List<DiaryEntry>> observeForUser(long userId);
}
