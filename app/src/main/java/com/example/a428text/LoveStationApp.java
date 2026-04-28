package com.example.a428text;

import android.app.Application;

import com.example.a428text.model.repository.AppRepository;
import com.example.a428text.model.util.ThemePreferences;

public class LoveStationApp extends Application {

    private AppRepository repository;

    @Override
    public void onCreate() {
        ThemePreferences.applyFromStorage(this);
        super.onCreate();
        repository = new AppRepository(this);
    }

    public AppRepository getRepository() {
        return repository;
    }
}
