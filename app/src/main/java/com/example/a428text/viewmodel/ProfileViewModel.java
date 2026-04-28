package com.example.a428text.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.a428text.LoveStationApp;
import com.example.a428text.model.entity.User;
import com.example.a428text.model.repository.AppRepository;

public class ProfileViewModel extends AndroidViewModel {

    private final AppRepository repo;
    private final MutableLiveData<User> user = new MutableLiveData<>();

    public ProfileViewModel(@NonNull Application application) {
        super(application);
        repo = ((LoveStationApp) application).getRepository();
    }

    public LiveData<User> getUser() {
        return user;
    }

    public void loadUser(long userId) {
        repo.getUser(userId, user::postValue);
    }

    public void saveProfile(long userId, String nickname, String partnerName) {
        repo.updateProfile(userId, nickname, partnerName);
        repo.getSessionManager().setNickname(nickname);
        loadUser(userId);
    }

    public String getBrokerUri() {
        return repo.getMqttBrokerUri();
    }

    public void saveBrokerUri(String uri) {
        repo.setMqttBrokerUri(uri);
    }

    public void logout() {
        repo.getSessionManager().logout();
    }
}
