package com.idlogichain.secureexchangeapp.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.idlogichain.secureexchangeapp.R;
import com.idlogichain.secureexchangeapp.network.ApiClient;
import com.idlogichain.secureexchangeapp.network.ApiService;
import com.idlogichain.secureexchangeapp.services.GpsTrackingService;
import com.idlogichain.secureexchangeapp.utils.TokenStorage;
import com.idlogichain.secureexchangeapp.utils.UiUtils;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private static final int LOCATION_REQUEST_CODE = 1001;

    private Button disable2faButton;
    private ApiService api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String token = TokenStorage.getToken(this);
        if (token == null || token.trim().isEmpty()) {
            openLogin();
            return;
        }

        setContentView(R.layout.activity_main);

        Button enable2faButton = findViewById(R.id.enable2faButton);
        disable2faButton = findViewById(R.id.disable2faButton);

        api = ApiClient.getClient(this).create(ApiService.class);

        enable2faButton.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, TwoFactorSetupActivity.class))
        );

        disable2faButton.setOnClickListener(v -> disableTwoFactor());

        Button btnParcels = findViewById(R.id.btnParcels);
        Button btnShipments = findViewById(R.id.btnShipments);
        Button btnDevices = findViewById(R.id.btnDevices);
        Button btnMap = findViewById(R.id.btnMap);
        Button btnScanner = findViewById(R.id.btnScanner);
        Button btnStartTracking = findViewById(R.id.btnStartTracking);
        Button btnStopTracking = findViewById(R.id.btnStopTracking);
        Button btnLogout = findViewById(R.id.btnLogout);
        Button btnPrivacy = findViewById(R.id.btnPrivacy);

        btnPrivacy.setOnClickListener(v ->
                startActivity(new Intent(this, PrivacyPolicyActivity.class))
        );

        btnParcels.setOnClickListener(v ->
                startActivity(new Intent(this, ParcelListActivity.class))
        );

        btnShipments.setOnClickListener(v ->
                startActivity(new Intent(this, ShipmentListActivity.class))
        );

        btnDevices.setOnClickListener(v ->
                startActivity(new Intent(this, DevicesActivity.class))
        );

        btnMap.setOnClickListener(v ->
                startActivity(new Intent(this, MapActivity.class))
        );

        btnScanner.setOnClickListener(v ->
                startActivity(new Intent(this, ScannerActivity.class))
        );

        btnStartTracking.setOnClickListener(v -> startTracking());

        btnStopTracking.setOnClickListener(v -> {
            Intent intent = new Intent(this, GpsTrackingService.class);
            stopService(intent);
            Toast.makeText(this, "Tracking stopped", Toast.LENGTH_SHORT).show();
        });

        btnLogout.setOnClickListener(v -> logout());
    }

    private void disableTwoFactor() {
        disable2faButton.setEnabled(false);

        api.disableTwoFactor().enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                disable2faButton.setEnabled(true);

                if (response.isSuccessful()) {
                    UiUtils.showToast(MainActivity.this, "2FA disabled");
                } else {
                    UiUtils.showError(MainActivity.this, "Failed to disable 2FA");
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                disable2faButton.setEnabled(true);
                UiUtils.showError(MainActivity.this, "Network error: " + t.getMessage());
            }
        });
    }

    private void startTracking() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_REQUEST_CODE
            );
            return;
        }

        Intent intent = new Intent(this, GpsTrackingService.class);
        intent.putExtra("trackingNumber", "1");

        ContextCompat.startForegroundService(this, intent);
        Toast.makeText(this, "Tracking started", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startTracking();
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void logout() {
        TokenStorage.saveToken(this, null);
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
        openLogin();
    }

    private void openLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}