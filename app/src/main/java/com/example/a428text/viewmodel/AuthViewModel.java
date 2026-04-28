package com.example.a428text.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.a428text.LoveStationApp;
import com.example.a428text.model.entity.User;
import com.example.a428text.model.repository.AppRepository;

public class AuthViewModel extends AndroidViewModel {

    private final AppRepository repo;
    private final MutableLiveData<String> toastMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loginSuccess = new MutableLiveData<>();
    private final MutableLiveData<Boolean> registerSuccess = new MutableLiveData<>();

    public AuthViewModel(@NonNull Application application) {
        super(application);
        repo = ((LoveStationApp) application).getRepository();
    }

    public LiveData<String> getToastMessage() {
        return toastMessage;
    }

    public LiveData<Boolean> getLoginSuccess() {
        return loginSuccess;
    }

    public LiveData<Boolean> getRegisterSuccess() {
        return registerSuccess;
    }

    public void login(String username, String password) {
        repo.login(username, password, new AppRepository.LoginCallback() {
            @Override
            public void onSuccess(User user) {
                repo.getSessionManager().login(user.getId(), user.getUsername(), user.getNickname());
                loginSuccess.postValue(true);
            }

            @Override
            public void onInvalidCredentials() {
                toastMessage.postValue("用户名或密码错误");
            }
        });
    }

    public void register(String username, String password, String nickname, String partnerName) {
        User user = new User(username, password, nickname, partnerName == null ? "" : partnerName);
        repo.register(user, new AppRepository.RegisterCallback() {
            @Override
            public void onSuccess() {
                registerSuccess.postValue(true);
            }

            @Override
            public void onUsernameTaken() {
                toastMessage.postValue("用户名已被注册");
            }
        });
    }

    public void clearToast() {
        toastMessage.setValue(null);
    }
}
