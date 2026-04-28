package com.example.a428text.model.entity;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "health_records")
public class HealthRecord {

    @PrimaryKey(autoGenerate = true)
    private long id;

    public HealthRecord() {
    }
    private long userId;
    private int steps;
    private int heartRate;
    private long recordedAt;
    /** Optional last MQTT sync note */
    private String syncNote;

    @Ignore
    public HealthRecord(long userId, int steps, int heartRate, long recordedAt, String syncNote) {
        this.userId = userId;
        this.steps = steps;
        this.heartRate = heartRate;
        this.recordedAt = recordedAt;
        this.syncNote = syncNote;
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

    public int getSteps() {
        return steps;
    }

    public void setSteps(int steps) {
        this.steps = steps;
    }

    public int getHeartRate() {
        return heartRate;
    }

    public void setHeartRate(int heartRate) {
        this.heartRate = heartRate;
    }

    public long getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(long recordedAt) {
        this.recordedAt = recordedAt;
    }

    public String getSyncNote() {
        return syncNote;
    }

    public void setSyncNote(String syncNote) {
        this.syncNote = syncNote;
    }
}
