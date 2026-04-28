package com.example.a428text.model.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.a428text.model.entity.AlbumPhoto;

import java.util.List;

@Dao
public interface AlbumDao {

    @Insert
    long insert(AlbumPhoto photo);

    @Delete
    void delete(AlbumPhoto photo);

    @Query("SELECT * FROM album_photos WHERE userId = :userId ORDER BY addedAt DESC")
    LiveData<List<AlbumPhoto>> observeForUser(long userId);
}
