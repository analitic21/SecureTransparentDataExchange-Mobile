package com.idlogichain.secureexchangeapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.idlogichain.secureexchangeapp.R;
import com.idlogichain.secureexchangeapp.models.Parcel;
import com.idlogichain.secureexchangeapp.network.ApiClient;
import com.idlogichain.secureexchangeapp.network.ApiService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ParcelDetailsActivity extends AppCompatActivity {

    private TextView tracking;
    private TextView status;
    private TextView from;
    private TextView to;
    private TextView lastUpdate;

    private Button refresh;
    private Button openMap;

    private int parcelId;
    private int shipmentId = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parcel_details);

        tracking = findViewById(R.id.trackingNumber);
        status = findViewById(R.id.status);
        from = findViewById(R.id.fromLocation);
        to = findViewById(R.id.toLocation);
        lastUpdate = findViewById(R.id.lastUpdate);

        refresh = findViewById(R.id.btnRefresh);
        openMap = findViewById(R.id.btnOpenMap);

        parcelId = getIntent().getIntExtra("parcelId", 0);

        if (parcelId <= 0) {
            Toast.makeText(this, "Invalid parcel id", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadParcel();

        refresh.setOnClickListener(v -> loadParcel());

        openMap.setOnClickListener(v -> {
            Intent i = new Intent(this, MapActivity.class);
            i.putExtra("parcelId", parcelId);
            i.putExtra("shipmentId", shipmentId);
            startActivity(i);
        });
    }

    private void loadParcel() {
        ApiService api = ApiClient.getClient(this).create(ApiService.class);

        api.getParcelById(parcelId).enqueue(new Callback<Parcel>() {
            @Override
            public void onResponse(Call<Parcel> call, Response<Parcel> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Parcel p = response.body();

                    tracking.setText("Tracking: " + safe(p.trackingNumber));
                    status.setText("Status: " + safe(p.status));
                    from.setText("Sender: " + safe(p.sender));
                    to.setText("Receiver: " + safe(p.receiver));
                    lastUpdate.setText("Last Update: " + getLastUpdateText(p));

                    if (p.shipment != null) {
                        shipmentId = p.shipment.id;
                    }
                } else {
                    Toast.makeText(ParcelDetailsActivity.this, "Failed to load parcel", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Parcel> call, Throwable t) {
                Toast.makeText(ParcelDetailsActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getLastUpdateText(Parcel p) {
        if (p.updatedAt != null && !p.updatedAt.trim().isEmpty()) {
            return p.updatedAt;
        }
        if (p.createdAt != null && !p.createdAt.trim().isEmpty()) {
            return p.createdAt;
        }
        return "—";
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "—" : value;
    }
}