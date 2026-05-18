package com.idlogichain.secureexchangeapp.notifications;

import android.content.Context;

public class PushMessageReceiver {

    public static void handle(Context context, String type, String message) {

        String title = "Notification";

        if (type.equals("geofence-alert"))
            title = "GeoFence Warning";

        if (type.equals("parcel-status"))
            title = "Parcel Update";

        NotificationHelper.show(context, title, message);
    }
}
