package com.idlogichain.secureexchangeapp.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.idlogichain.secureexchangeapp.models.Shipment;
import com.idlogichain.secureexchangeapp.network.ApiClient;
import com.idlogichain.secureexchangeapp.network.ApiService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.idlogichain.secureexchangeapp.R;
import com.idlogichain.secureexchangeapp.utils.Logger;
import com.idlogichain.secureexchangeapp.utils.UiUtils;

public class ScannerActivity extends AppCompatActivity {

    private TextView txtResult;
    private Button btnStartScan;

    private final ActivityResultLauncher<String> cameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    startScan();
                } else {
                    Logger.error("Camera permission denied");
                    UiUtils.showError(this, "Camera permission denied");
                }
            });
    private void openShipmentByTracking(String trackingNumber) {
        ApiService api = ApiClient.getClient(this).create(ApiService.class);

        api.searchShipmentByTracking(trackingNumber).enqueue(new Callback<Shipment>() {
            @Override
            public void onResponse(Call<Shipment> call, Response<Shipment> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Shipment shipment = response.body();

                    Intent intent = new Intent(ScannerActivity.this, ShipmentDetailsActivity.class);
                    intent.putExtra("shipmentId", shipment.id);
                    startActivity(intent);
                } else {
                    txtResult.setText("Shipment not found: " + trackingNumber);
                    UiUtils.showError(ScannerActivity.this, "Shipment not found");
                }
            }

            @Override
            public void onFailure(Call<Shipment> call, Throwable t) {
                UiUtils.showError(ScannerActivity.this, "Network error: " + t.getMessage());
            }
        });
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scanner);

        txtResult = findViewById(R.id.txtResult);
        btnStartScan = findViewById(R.id.btnStartScan);

        btnStartScan.setOnClickListener(v -> checkCameraPermissionAndScan());
    }

    private void checkCameraPermissionAndScan() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            startScan();
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void startScan() {
        IntentIntegrator integrator = new IntentIntegrator(this);
        integrator.setDesiredBarcodeFormats(IntentIntegrator.ALL_CODE_TYPES);
        integrator.setPrompt("Scan QR or barcode");
        integrator.setBeepEnabled(true);
        integrator.setOrientationLocked(false);
        integrator.initiateScan();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);

        if (result != null) {
            if (result.getContents() == null) {
                Logger.debug("Scan canceled");
                UiUtils.showToast(this, "Scan canceled");
            } else {
                String scanned = result.getContents().trim();

                if (scanned.isEmpty()) {
                    UiUtils.showToast(this, "Empty scan result");
                    return;
                }

                txtResult.setText("Scanned: " + scanned);
                openShipmentByTracking(scanned);
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }
}