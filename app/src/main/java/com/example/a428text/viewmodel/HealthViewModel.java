package com.example.a428text.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.a428text.LoveStationApp;
import com.example.a428text.model.entity.HealthRecord;
import com.example.a428text.model.mqtt.MqttSyncHelper;
import com.example.a428text.model.repository.AppRepository;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

public class HealthViewModel extends AndroidViewModel {

    private final AppRepository repo;
    private final MutableLiveData<String> mqttStatus = new MutableLiveData<>();

    public HealthViewModel(@NonNull Application application) {
        super(application);
        repo = ((LoveStationApp) application).getRepository();
    }

    public LiveData<List<HealthRecord>> records(long userId) {
        return repo.health(userId);
    }

    public LiveData<String> getMqttStatus() {
        return mqttStatus;
    }

    public void saveLocal(long userId, int steps, int heartRate) {
        String note = "本地保存";
        repo.insertHealth(new HealthRecord(userId, steps, heartRate, System.currentTimeMillis(), note));
    }

    public void saveAndPublishMqtt(long userId, int steps, int heartRate) {
        String broker = repo.getMqttBrokerUri();
        String topic = "lovestation/health/" + userId;
        String json;
        try {
            JSONObject o = new JSONObject();
            o.put("userId", userId);
            o.put("steps", steps);
            o.put("heartRate", heartRate);
            o.put("time", System.currentTimeMillis());
            json = o.toString();
        } catch (JSONException e) {
            mqttStatus.postValue("JSON 错误");
            return;
        }

        MqttSyncHelper.publishJson(getApplication(), broker, topic, json, (success, detail) -> {
            String note = success ? ("MQTT: " + detail) : ("MQTT失败: " + detail);
            repo.insertHealth(new HealthRecord(userId, steps, heartRate, System.currentTimeMillis(), note));
            mqttStatus.setValue(detail);
        });
    }
}
