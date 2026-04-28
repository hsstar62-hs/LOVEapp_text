package com.example.a428text.model.entity;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "anniversaries")
public class Anniversary {

    @PrimaryKey(autoGenerate = true)
    private long id;

    public Anniversary() {
    }

    private long userId;
    private String title;
    private long dateMillis;

    @Ignore
    public Anniversary(long userId, String title, long dateMillis) {
        this.userId = userId;
        this.title = title;
        this.dateMillis = dateMillis;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public long getDateMillis() {
        return dateMillis;
    }

    public void setDateMillis(long dateMillis) {
        this.dateMillis = dateMillis;
    }
}
