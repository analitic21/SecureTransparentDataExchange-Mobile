package com.idlogichain.secureexchangeapp.activities;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.idlogichain.secureexchangeapp.R;
import com.idlogichain.secureexchangeapp.models.GeoFenceZone;
import com.idlogichain.secureexchangeapp.models.IoTDevice;
import com.idlogichain.secureexchangeapp.network.ApiClient;
import com.idlogichain.secureexchangeapp.network.ApiService;
import com.idlogichain.secureexchangeapp.services.IoTWebSocketService;
import com.idlogichain.secureexchangeapp.utils.TokenStorage;

import org.osmdroid.config.Configuration;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polygon;
import org.osmdroid.views.overlay.Polyline;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MapActivity extends AppCompatActivity {

    private MapView map;
    private final IoTWebSocketService wsClient = new IoTWebSocketService();

    private final Map<String, Marker> markers = new HashMap<>();
    private final Map<String, Polyline> paths = new HashMap<>();

    private List<GeoFenceZone> zones = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Configuration.getInstance().setUserAgentValue(getPackageName());
        setContentView(R.layout.activity_map);

        map = findViewById(R.id.osmMap);
        map.setMultiTouchControls(true);
        map.getController().setZoom(6.0);
        map.getController().setCenter(new GeoPoint(56.9496, 24.1052));

        loadZones();
        loadDevices();
        connectWebSocket();
    }

    private void loadZones() {

        ApiService api = ApiClient.getClient(this).create(ApiService.class);
        api.getZones().enqueue(new Callback<List<GeoFenceZone>>() {
            @Override
            public void onResponse(Call<List<GeoFenceZone>> call, Response<List<GeoFenceZone>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    zones = response.body();
                    drawZones();
                }
            }

            @Override
            public void onFailure(Call<List<GeoFenceZone>> call, Throwable t) {
            }
        });
    }

    private void drawZones() {
        for (GeoFenceZone z : zones) {
            Polygon circle = new Polygon();
            circle.setPoints(Polygon.pointsAsCircle(
                    new GeoPoint(z.centerLat, z.centerLng),
                    z.radiusMeters
            ));

            circle.setFillColor(0x33FF0000);
            circle.setStrokeColor(0xFFFF0000);

            map.getOverlays().add(circle);
        }
    }

    private void loadDevices() {

        ApiService api = ApiClient.getClient(this).create(ApiService.class);
        api.getDevices().enqueue(new Callback<List<IoTDevice>>() {
            @Override
            public void onResponse(Call<List<IoTDevice>> call, Response<List<IoTDevice>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (IoTDevice d : response.body()) {
                        updateMarker(d);
                    }
                }
            }

            @Override
            public void onFailure(Call<List<IoTDevice>> call, Throwable t) {
            }
        });
    }

    private void connectWebSocket() {
        String token = TokenStorage.getToken(this);

        if (token == null || token.isEmpty()) return;

        wsClient.connect(this, "wss://api.idlogichain.com/ws/iot?token=" + token);
    }

    private void updateMarker(IoTDevice d) {
        if (d.latitude == null || d.longitude == null) return;

        GeoPoint p = new GeoPoint(d.latitude, d.longitude);

        Marker marker = markers.get(d.trackingNumber);

        if (marker == null) {
            marker = new Marker(map);
            marker.setTitle(d.trackingNumber);
            map.getOverlays().add(marker);
            markers.put(d.trackingNumber, marker);
        }

        marker.setPosition(p);
        marker.setSnippet("Device: " + d.id);
        map.invalidate();

        checkGeoFence(d);
    }

    private void updatePath(IoTDevice d) {
        if (d.latitude == null || d.longitude == null) return;

        Polyline line = paths.get(d.trackingNumber);

        if (line == null) {
            line = new Polyline();
            map.getOverlays().add(line);
            paths.put(d.trackingNumber, line);
        }

        List<GeoPoint> pts = new ArrayList<>(line.getActualPoints());
        pts.add(new GeoPoint(d.latitude, d.longitude));

        line.setPoints(pts);
    }

    private void checkGeoFence(IoTDevice d) {
        if (d.latitude == null || d.longitude == null) return;

        for (GeoFenceZone z : zones) {
            double dist = distance(
                    z.centerLat, z.centerLng,
                    d.latitude, d.longitude
            );

            if (dist > z.radiusMeters) {
                Toast.makeText(
                        this,
                        "Device " + d.trackingNumber + " LEFT ZONE " + z.name,
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }

    private double distance(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371000;

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a =
                Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                        Math.cos(Math.toRadians(lat1)) *
                                Math.cos(Math.toRadians(lat2)) *
                                Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return R * c;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        wsClient.disconnect();
    }
}