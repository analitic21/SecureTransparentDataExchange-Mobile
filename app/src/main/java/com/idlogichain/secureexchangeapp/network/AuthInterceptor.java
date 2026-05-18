package com.idlogichain.secureexchangeapp.network;

import android.content.Context;

import com.idlogichain.secureexchangeapp.utils.TokenStorage;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class AuthInterceptor implements Interceptor {

    private final Context context;

    public AuthInterceptor(Context context) {
        this.context = context.getApplicationContext();
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        String token = TokenStorage.getToken(context);

        Request original = chain.request();
        Request.Builder requestBuilder = original.newBuilder();

        if (token != null && !token.trim().isEmpty()) {
            requestBuilder.header("Authorization", "Bearer " + token.trim());
        }

        return chain.proceed(requestBuilder.build());
    }
}