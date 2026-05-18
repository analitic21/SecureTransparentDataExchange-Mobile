package com.idlogichain.secureexchangeapp.services;

import android.content.Context;

import com.idlogichain.secureexchangeapp.notifications.NotificationHelper;
import com.idlogichain.secureexchangeapp.utils.TokenStorage;

import org.json.JSONObject;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;

public class IoTWebSocketService {

    private WebSocket webSocket;

    public void connect(Context context, String wsUrlBase) {
        String token = TokenStorage.getToken(context);
        if (token == null || token.isEmpty()) {
            return;
        }

        String url = wsUrlBase + "?access_token=" + token;

        OkHttpClient client = new OkHttpClient();

        Request request = new Request.Builder()
                .url(url)
                .build();

        webSocket = client.newWebSocket(request, new WebSocketListener() {
            @Override
            public void onMessage(WebSocket webSocket, String text) {
                try {
                    JSONObject msg = new JSONObject(text);

                    String type = msg.optString("type", "");
                    String message = msg.optString("message", "");

                    if ("geofence-alert".equals(type)) {
                        NotificationHelper.show(
                                context,
                                "GeoFence Alert",
                                message
                        );
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(WebSocket webSocket, Throwable t, Response response) {
                t.printStackTrace();
            }
        });
    }

    public void disconnect() {
        if (webSocket != null) {
            webSocket.close(1000, "closed");
            webSocket = null;
        }
    }
}