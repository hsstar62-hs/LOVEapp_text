package com.example.a428text.model.repository;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.lifecycle.LiveData;

import com.example.a428text.model.dao.AlbumDao;
import com.example.a428text.model.dao.AnniversaryDao;
import com.example.a428text.model.dao.DiaryDao;
import com.example.a428text.model.dao.HealthDao;
import com.example.a428text.model.dao.UserDao;
import com.example.a428text.model.db.AppDatabase;
import com.example.a428text.model.entity.AlbumPhoto;
import com.example.a428text.model.entity.Anniversary;
import com.example.a428text.model.entity.DiaryEntry;
import com.example.a428text.model.entity.HealthRecord;
import com.example.a428text.model.entity.User;
import com.example.a428text.model.util.SessionManager;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class AppRepository {

    private static final String PREFS_APP = "lovestation_app";
    private static final String KEY_BROKER_URI = "mqtt_broker_uri";

    private final UserDao userDao;
    private final AnniversaryDao anniversaryDao;
    private final DiaryDao diaryDao;
    private final AlbumDao albumDao;
    private final HealthDao healthDao;
    private final SessionManager sessionManager;
    private final SharedPreferences appPrefs;
    private final Executor io = Executors.newSingleThreadExecutor();

    public AppRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        userDao = db.userDao();
        anniversaryDao = db.anniversaryDao();
        diaryDao = db.diaryDao();
        albumDao = db.albumDao();
        healthDao = db.healthDao();
        sessionManager = new SessionManager(context);
        appPrefs = context.getApplicationContext().getSharedPreferences(PREFS_APP, Context.MODE_PRIVATE);
    }

    public SessionManager getSessionManager() {
        return sessionManager;
    }

    public String getMqttBrokerUri() {
        return appPrefs.getString(KEY_BROKER_URI, "tcp://broker.hivemq.com:1883");
    }

    public void setMqttBrokerUri(String uri) {
        appPrefs.edit().putString(KEY_BROKER_URI, uri).apply();
    }

    public interface RegisterCallback {
        void onSuccess();

        void onUsernameTaken();
    }

    public void register(User user, RegisterCallback callback) {
        io.execute(() -> {
            User existing = userDao.findByUsername(user.getUsername());
            if (existing != null) {
                callback.onUsernameTaken();
                return;
            }
            userDao.insert(user);
            callback.onSuccess();
        });
    }

    public interface LoginCallback {
        void onSuccess(User user);

        void onInvalidCredentials();
    }

    public void login(String username, String password, LoginCallback callback) {
        io.execute(() -> {
            User u = userDao.findByUsername(username);
            if (u == null || !password.equals(u.getPassword())) {
                callback.onInvalidCredentials();
                return;
            }
            callback.onSuccess(u);
        });
    }

    public void updateProfile(long userId, String nickname, String partnerName) {
        io.execute(() -> {
            User u = userDao.findById(userId);
            if (u == null) return;
            u.setNickname(nickname);
            u.setPartnerName(partnerName);
            userDao.update(u);
        });
    }

    public void getUser(long userId, UserCallback callback) {
        io.execute(() -> callback.onUser(userDao.findById(userId)));
    }

    public interface UserCallback {
        void onUser(User user);
    }

    public LiveData<java.util.List<Anniversary>> anniversaries(long userId) {
        return anniversaryDao.observeForUser(userId);
    }

    public void insertAnniversary(Anniversary a) {
        io.execute(() -> anniversaryDao.insert(a));
    }

    public void deleteAnniversary(Anniversary a) {
        io.execute(() -> anniversaryDao.delete(a));
    }

    public LiveData<java.util.List<DiaryEntry>> diary(long userId) {
        return diaryDao.observeForUser(userId);
    }

    public void insertDiary(DiaryEntry e) {
        io.execute(() -> diaryDao.insert(e));
    }

    public void deleteDiary(DiaryEntry e) {
        io.execute(() -> diaryDao.delete(e));
    }

    public LiveData<java.util.List<AlbumPhoto>> album(long userId) {
        return albumDao.observeForUser(userId);
    }

    public void insertPhoto(AlbumPhoto p) {
        io.execute(() -> albumDao.insert(p));
    }

    public void deletePhoto(AlbumPhoto p) {
        io.execute(() -> albumDao.delete(p));
    }

    public LiveData<java.util.List<HealthRecord>> health(long userId) {
        return healthDao.observeRecentForUser(userId);
    }

    public void insertHealth(HealthRecord r) {
        io.execute(() -> healthDao.insert(r));
    }
}
