package com.idlogichain.secureexchangeapp.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.idlogichain.secureexchangeapp.R;
import com.idlogichain.secureexchangeapp.models.Shipment;
import com.idlogichain.secureexchangeapp.network.ApiClient;
import com.idlogichain.secureexchangeapp.network.ApiService;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ShipmentDetailsActivity extends AppCompatActivity {

    private TextView trackingText;
    private TextView statusText;
    private TextView paymentText;
    private TextView createdText;

    private Button refreshButton;
    private Button updatePaymentButton;
    private Button cancelShipmentButton;

    private Spinner paymentSpinner;

    private int shipmentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shipment_details);

        trackingText = findViewById(R.id.shipmentTracking);
        statusText = findViewById(R.id.shipmentStatus);
        paymentText = findViewById(R.id.shipmentPaymentStatus);
        createdText = findViewById(R.id.shipmentCreatedAt);

        refreshButton = findViewById(R.id.btnRefreshShipment);
        updatePaymentButton = findViewById(R.id.btnUpdateShipmentStatus);
        cancelShipmentButton = findViewById(R.id.btnCancelShipment);
        paymentSpinner = findViewById(R.id.shipmentStatusSpinner);

        shipmentId = getIntent().getIntExtra("shipmentId", 0);
        if (shipmentId <= 0) {
            Toast.makeText(this, "Invalid shipment id", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // IMPORTANT: under current backend we update PaymentStatus, not Shipment Status
        String[] paymentStatuses = {"Pending", "Paid", "Failed"};
        paymentSpinner.setAdapter(
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_dropdown_item,
                        paymentStatuses
                )
        );

        loadShipment();

        refreshButton.setOnClickListener(v -> loadShipment());
        updatePaymentButton.setOnClickListener(v -> updatePaymentStatus());
        cancelShipmentButton.setOnClickListener(v -> cancelShipment());
    }

    private void loadShipment() {
        ApiService api = ApiClient.getClient(this).create(ApiService.class);

        api.getShipmentById(shipmentId).enqueue(new Callback<Shipment>() {
            @Override
            public void onResponse(Call<Shipment> call, Response<Shipment> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Shipment s = response.body();

                    trackingText.setText("Tracking: " + safe(s.trackingNumber));
                    statusText.setText("Status: " + safe(s.status));
                    paymentText.setText("Payment: " + safe(s.paymentStatus));
                    createdText.setText("Created: " + safe(s.createdAt));

                    setSpinnerToCurrentPaymentStatus(s.paymentStatus);
                } else {
                    Toast.makeText(ShipmentDetailsActivity.this, "Failed to load shipment", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Shipment> call, Throwable t) {
                Toast.makeText(ShipmentDetailsActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updatePaymentStatus() {
        ApiService api = ApiClient.getClient(this).create(ApiService.class);

        Shipment req = new Shipment();
        req.paymentStatus = paymentSpinner.getSelectedItem().toString();

        api.updateShipment(shipmentId, req).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ShipmentDetailsActivity.this, "Payment status updated", Toast.LENGTH_SHORT).show();
                    loadShipment();
                } else {
                    Toast.makeText(ShipmentDetailsActivity.this, "Failed to update payment status", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(ShipmentDetailsActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void cancelShipment() {
        ApiService api = ApiClient.getClient(this).create(ApiService.class);

        api.deleteShipment(shipmentId).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ShipmentDetailsActivity.this, "Shipment canceled", Toast.LENGTH_SHORT).show();
                    loadShipment();
                } else {
                    Toast.makeText(ShipmentDetailsActivity.this, "Failed to cancel shipment", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(ShipmentDetailsActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setSpinnerToCurrentPaymentStatus(String currentStatus) {
        if (currentStatus == null) return;

        ArrayAdapter adapter = (ArrayAdapter) paymentSpinner.getAdapter();
        for (int i = 0; i < adapter.getCount(); i++) {
            String item = String.valueOf(adapter.getItem(i));
            if (item.equalsIgnoreCase(currentStatus)) {
                paymentSpinner.setSelection(i);
                break;
            }
        }
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "—" : value;
    }
}