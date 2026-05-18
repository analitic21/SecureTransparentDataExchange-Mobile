package com.idlogichain.secureexchangeapp.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.idlogichain.secureexchangeapp.R;
import com.idlogichain.secureexchangeapp.models.Parcel;
import com.idlogichain.secureexchangeapp.models.StatusUpdateRequest;
import com.idlogichain.secureexchangeapp.network.ApiClient;
import com.idlogichain.secureexchangeapp.network.ApiService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CourierStatusUpdateActivity extends AppCompatActivity {

    private int parcelId;

    private TextView trackingNumber;
    private TextView routeInfo;
    private TextView currentStatus;

    private Button btnPickedUp;
    private Button btnInTransit;
    private Button btnDelivered;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_courier_status_update);

        parcelId = getIntent().getIntExtra("parcelId", 0);

        trackingNumber = findViewById(R.id.trackingNumber);
        routeInfo = findViewById(R.id.routeInfo);
        currentStatus = findViewById(R.id.currentStatus);

        btnPickedUp = findViewById(R.id.btnPickedUp);
        btnInTransit = findViewById(R.id.btnInTransit);
        btnDelivered = findViewById(R.id.btnDelivered);

        loadParcel();

        btnPickedUp.setOnClickListener(v -> updateStatus("Picked Up"));
        btnInTransit.setOnClickListener(v -> updateStatus("In Transit"));
        btnDelivered.setOnClickListener(v -> updateStatus("Delivered"));
    }

    private void loadParcel() {
        ApiService api = ApiClient.getClient(this).create(ApiService.class);

        api.getParcelById(parcelId).enqueue(new Callback<Parcel>() {
            @Override
            public void onResponse(Call<Parcel> call, Response<Parcel> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Parcel p = response.body();

                    trackingNumber.setText("Tracking: " + safe(p.trackingNumber));
                    routeInfo.setText(safe(p.sender) + " → " + safe(p.receiver));
                    currentStatus.setText("Status: " + safe(p.status));
                } else {
                    Toast.makeText(
                            CourierStatusUpdateActivity.this,
                            "Failed to load parcel",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }

            @Override
            public void onFailure(Call<Parcel> call, Throwable t) {
                Toast.makeText(
                        CourierStatusUpdateActivity.this,
                        "Network error: " + t.getMessage(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    private void updateStatus(String status) {
        ApiService api = ApiClient.getClient(this).create(ApiService.class);

        StatusUpdateRequest req = new StatusUpdateRequest(parcelId, status);

        api.updateParcelStatus(req).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(
                            CourierStatusUpdateActivity.this,
                            "Status updated!",
                            Toast.LENGTH_SHORT
                    ).show();
                    loadParcel();
                } else {
                    Toast.makeText(
                            CourierStatusUpdateActivity.this,
                            "Failed to update status",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(
                        CourierStatusUpdateActivity.this,
                        "Network error: " + t.getMessage(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "—" : value;
    }
}