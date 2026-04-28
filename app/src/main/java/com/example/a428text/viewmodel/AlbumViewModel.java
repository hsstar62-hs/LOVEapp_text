package com.example.a428text.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.a428text.LoveStationApp;
import com.example.a428text.model.entity.AlbumPhoto;
import com.example.a428text.model.repository.AppRepository;

import java.util.List;

public class AlbumViewModel extends AndroidViewModel {

    private final AppRepository repo;

    public AlbumViewModel(@NonNull Application application) {
        super(application);
        repo = ((LoveStationApp) application).getRepository();
    }

    public LiveData<List<AlbumPhoto>> photos(long userId) {
        return repo.album(userId);
    }

    public void addPhoto(long userId, String uri, String caption) {
        repo.insertPhoto(new AlbumPhoto(userId, uri, caption, System.currentTimeMillis()));
    }

    public void removePhoto(AlbumPhoto photo) {
        repo.deletePhoto(photo);
    }
}
