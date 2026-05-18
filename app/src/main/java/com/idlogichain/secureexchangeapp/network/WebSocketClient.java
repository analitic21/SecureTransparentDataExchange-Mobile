package com.idlogichain.secureexchangeapp.network;

import android.util.Log;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;

public class WebSocketClient {

    private WebSocket webSocket;

    public interface MessageListener {
        void onMessage(String msg);
    }

    public void connect(String url, String token, MessageListener listener) {
        OkHttpClient client = new OkHttpClient();

        Request request = new Request.Builder()
                .url(url + "?access_token=" + token)
                .build();

        webSocket = client.newWebSocket(request, new WebSocketListener() {
            @Override
            public void onMessage(WebSocket ws, String text) {
                listener.onMessage(text);
            }

            @Override
            public void onFailure(WebSocket ws, Throwable t, Response r) {
                Log.e("WS", "Error: " + t.getMessage());
            }
        });
    }

    public void close() {
        if (webSocket != null) {
            webSocket.close(1000, "closed");
        }
    }
}