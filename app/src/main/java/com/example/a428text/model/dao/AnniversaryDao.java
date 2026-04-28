package com.example.a428text.model.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.a428text.model.entity.Anniversary;

import java.util.List;

@Dao
public interface AnniversaryDao {

    @Insert
    long insert(Anniversary anniversary);

    @Delete
    void delete(Anniversary anniversary);

    @Query("SELECT * FROM anniversaries WHERE userId = :userId ORDER BY dateMillis ASC")
    LiveData<List<Anniversary>> observeForUser(long userId);
}
