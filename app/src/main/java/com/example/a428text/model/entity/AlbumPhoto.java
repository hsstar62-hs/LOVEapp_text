package com.example.a428text.model.entity;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "album_photos")
public class AlbumPhoto {

    @PrimaryKey(autoGenerate = true)
    private long id;

    public AlbumPhoto() {
    }
    private long userId;
    private String uriString;
    private String caption;
    private long addedAt;

    @Ignore
    public AlbumPhoto(long userId, String uriString, String caption, long addedAt) {
        this.userId = userId;
        this.uriString = uriString;
        this.caption = caption;
        this.addedAt = addedAt;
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

    public String getUriString() {
        return uriString;
    }

    public void setUriString(String uriString) {
        this.uriString = uriString;
    }

    public String getCaption() {
        return caption;
    }

    public void setCaption(String caption) {
        this.caption = caption;
    }

    public long getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(long addedAt) {
        this.addedAt = addedAt;
    }
}
