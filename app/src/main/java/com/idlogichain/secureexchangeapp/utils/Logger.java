package com.idlogichain.secureexchangeapp.utils;

import android.util.Log;

public class Logger {

    private static final String TAG = "SecureApp";

    public static void debug(String message) {
        Log.d(TAG, message);
    }

    public static void error(String message) {
        Log.e(TAG, message);
    }
}