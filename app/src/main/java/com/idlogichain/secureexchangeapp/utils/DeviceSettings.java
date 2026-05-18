package com.idlogichain.secureexchangeapp.utils;

import android.content.Context;

public class DeviceSettings {

    public static void saveDeviceId(Context c, int id) {
        c.getSharedPreferences("iot", Context.MODE_PRIVATE)
                .edit()
                .putInt("deviceId", id)
                .apply();
    }

    public static int getDeviceId(Context c) {
        return c.getSharedPreferences("iot", Context.MODE_PRIVATE)
                .getInt("deviceId", 1);
    }
}