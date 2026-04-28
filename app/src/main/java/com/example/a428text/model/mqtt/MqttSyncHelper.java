package com.example.a428text.model.mqtt;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import org.eclipse.paho.android.service.MqttAndroidClient;
import org.eclipse.paho.client.mqttv3.IMqttActionListener;
import org.eclipse.paho.client.mqttv3.IMqttToken;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;

import java.nio.charset.StandardCharsets;

/**
 * Publishes health JSON to an MQTT broker (demo). Requires {@code INTERNET} permission.
 */
public final class MqttSyncHelper {

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private MqttSyncHelper() {
    }

    public interface PublishCallback {
        void onDone(boolean success, String detail);
    }

    public static void publishJson(
            Context context,
            String brokerUri,
            String topic,
            String jsonPayload,
            PublishCallback callback
    ) {
        Context app = context.getApplicationContext();
        String clientId = "lovestation_" + System.currentTimeMillis();
        MqttAndroidClient client = new MqttAndroidClient(app, brokerUri, clientId);

        MqttConnectOptions options = new MqttConnectOptions();
        options.setAutomaticReconnect(false);
        options.setConnectionTimeout(10);

        try {
            client.connect(options, null, new IMqttActionListener() {
                @Override
                public void onSuccess(IMqttToken asyncActionToken) {
                    try {
                        MqttMessage msg = new MqttMessage(jsonPayload.getBytes(StandardCharsets.UTF_8));
                        msg.setQos(1);
                        msg.setRetained(false);
                        client.publish(topic, msg, null, new IMqttActionListener() {
                            @Override
                            public void onSuccess(IMqttToken asyncActionToken) {
                                try {
                                    client.disconnect();
                                } catch (Exception ignored) {
                                }
                                post(callback, true, "MQTT 发布成功");
                            }

                            @Override
                            public void onFailure(IMqttToken asyncActionToken, Throwable exception) {
                                disconnectQuietly(client);
                                post(callback, false, exception != null ? exception.getMessage() : "发布失败");
                            }
                        });
                    } catch (MqttException e) {
                        disconnectQuietly(client);
                        post(callback, false, e.getMessage());
                    }
                }

                @Override
                public void onFailure(IMqttToken asyncActionToken, Throwable exception) {
                    disconnectQuietly(client);
                    post(callback, false, exception != null ? exception.getMessage() : "连接失败");
                }
            });
        } catch (MqttException e) {
            post(callback, false, e.getMessage());
        }
    }

    private static void disconnectQuietly(MqttAndroidClient client) {
        try {
            if (client.isConnected()) {
                client.disconnect();
            }
        } catch (Exception ignored) {
        }
    }

    private static void post(PublishCallback cb, boolean ok, String detail) {
        MAIN.post(() -> cb.onDone(ok, detail));
    }
}
