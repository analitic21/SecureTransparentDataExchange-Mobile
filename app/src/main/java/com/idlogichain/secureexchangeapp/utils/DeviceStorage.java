package com.idlogichain.secureexchangeapp.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class DeviceStorage {

    private static final String PREF = "iot_prefs";
    private static final String KEY_DEVICE_ID = "device_id";

    public static void saveDeviceId(Context ctx, int deviceId) {
        SharedPreferences sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        sp.edit().putInt(KEY_DEVICE_ID, deviceId).apply();
    }

    public static int getDeviceId(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        return sp.getInt(KEY_DEVICE_ID, -1);
    }

    public static void clear(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        sp.edit().clear().apply();
    }
}
