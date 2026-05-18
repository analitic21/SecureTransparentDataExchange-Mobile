package com.idlogichain.secureexchangeapp.services;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.idlogichain.secureexchangeapp.R;
import com.idlogichain.secureexchangeapp.adapters.LocationHelper;
import com.idlogichain.secureexchangeapp.models.TelemetryDto;
import com.idlogichain.secureexchangeapp.network.ApiClient;
import com.idlogichain.secureexchangeapp.network.ApiService;
import com.idlogichain.secureexchangeapp.utils.Logger;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GpsTrackingService extends Service {

    private static final int NOTIFICATION_ID = 1001;
    private static final String CHANNEL_ID = "gps_tracking_channel";
    private static final int UPDATE_INTERVAL = 15000;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private IoTWebSocketService wsService;
    private LocationHelper locationHelper;

    private String trackingNumber = "1";

    private final Runnable trackingRunnable = new Runnable() {
        @Override
        public void run() {
            sendLocation();
            handler.postDelayed(this, UPDATE_INTERVAL);
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();

        try {
            locationHelper = new LocationHelper(this);
            createNotificationChannel();
            startForeground(NOTIFICATION_ID, buildNotification());
            Logger.debug("GpsTrackingService created");
        } catch (Exception e) {
            Logger.error("GpsTrackingService onCreate failed: " + e.getMessage());
            stopSelf();
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        try {
            if (intent != null) {
                String incomingTracking = intent.getStringExtra("trackingNumber");
                if (incomingTracking != null && !incomingTracking.trim().isEmpty()) {
                    trackingNumber = incomingTracking;
                }
            }

            Logger.debug("GpsTrackingService started with trackingNumber: " + trackingNumber);

            if (!hasLocationPermission()) {
                Logger.error("Location permission not granted");
                stopSelf();
                return START_NOT_STICKY;
            }

            if (wsService == null) {
                wsService = new IoTWebSocketService();
                wsService.connect(this, "wss://api.idlogichain.com/ws/iot");
            }

            handler.removeCallbacks(trackingRunnable);
            handler.post(trackingRunnable);

            return START_STICKY;

        } catch (Exception e) {
            Logger.error("GpsTrackingService onStartCommand failed: " + e.getMessage());
            stopSelf();
            return START_NOT_STICKY;
        }
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void sendLocation() {
        try {
            if (!hasLocationPermission()) {
                Logger.error("Missing location permission during tracking");
                return;
            }

            locationHelper.getLastLocation(location -> {
                try {
                    if (location == null) {
                        Logger.error("Location is null");
                        return;
                    }

                    double lat = location.getLatitude();
                    double lng = location.getLongitude();

                    Logger.debug("Sending telemetry: " + lat + ", " + lng + ", tracking=" + trackingNumber);

                    TelemetryDto req = new TelemetryDto();
                    req.trackingNumber = trackingNumber;
                    req.latitude = lat;
                    req.longitude = lng;

                    ApiService api = ApiClient.getClient(GpsTrackingService.this).create(ApiService.class);

                    api.sendTelemetry(req).enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                            Logger.debug("Telemetry response code: " + response.code());
                        }

                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {
                            Logger.error("Telemetry send failed: " + t.getMessage());
                        }
                    });

                } catch (Exception e) {
                    Logger.error("sendLocation callback failed: " + e.getMessage());
                }
            });

        } catch (Exception e) {
            Logger.error("sendLocation failed: " + e.getMessage());
        }
    }

    private Notification buildNotification() {
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("IoT Tracking Active")
                .setContentText("GPS tracking is running")
                .setSmallIcon(R.mipmap.ic_launcher)
                .setOngoing(true)
                .build();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "GPS Tracking",
                    NotificationManager.IMPORTANCE_LOW
            );

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        handler.removeCallbacksAndMessages(null);

        if (wsService != null) {
            wsService.disconnect();
        }

        Logger.debug("GpsTrackingService destroyed");
    }
}