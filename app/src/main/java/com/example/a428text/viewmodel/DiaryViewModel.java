package com.example.a428text.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.a428text.LoveStationApp;
import com.example.a428text.model.entity.DiaryEntry;
import com.example.a428text.model.repository.AppRepository;

import java.util.List;

public class DiaryViewModel extends AndroidViewModel {

    private final AppRepository repo;

    public DiaryViewModel(@NonNull Application application) {
        super(application);
        repo = ((LoveStationApp) application).getRepository();
    }

    public LiveData<List<DiaryEntry>> entries(long userId) {
        return repo.diary(userId);
    }

    public void add(long userId, String title, String content) {
        repo.insertDiary(new DiaryEntry(userId, title, content, System.currentTimeMillis()));
    }

    public void remove(DiaryEntry e) {
        repo.deleteDiary(e);
    }
}
