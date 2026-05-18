package com.idlogichain.secureexchangeapp.utils;

import android.content.Context;
import android.widget.Toast;

public class UiUtils {

    public static void showToast(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    public static void showError(Context context, String message) {
        Toast.makeText(context, "Error: " + message, Toast.LENGTH_LONG).show();
    }
}