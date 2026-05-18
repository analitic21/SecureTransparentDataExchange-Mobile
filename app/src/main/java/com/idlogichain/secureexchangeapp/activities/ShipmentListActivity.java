package com.idlogichain.secureexchangeapp.activities;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.idlogichain.secureexchangeapp.R;
import com.idlogichain.secureexchangeapp.adapters.ShipmentAdapter;
import com.idlogichain.secureexchangeapp.models.Shipment;
import com.idlogichain.secureexchangeapp.network.ApiClient;
import com.idlogichain.secureexchangeapp.network.ApiService;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ShipmentListActivity extends AppCompatActivity {

    private ListView shipmentList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shipment_list);

        shipmentList = findViewById(R.id.shipmentList);

        loadShipments();
    }

    private void loadShipments() {
        ApiService api = ApiClient.getClient(this).create(ApiService.class);

        api.getMyShipments().enqueue(new Callback<List<Shipment>>() {
            @Override
            public void onResponse(Call<List<Shipment>> call, Response<List<Shipment>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Shipment> shipments = response.body();

                    shipmentList.setAdapter(new ShipmentAdapter(ShipmentListActivity.this, shipments));

                    shipmentList.setOnItemClickListener((parent, view, position, id) -> {
                        Shipment s = shipments.get(position);

                        Intent intent = new Intent(ShipmentListActivity.this, ShipmentDetailsActivity.class);
                        intent.putExtra("shipmentId", s.id);
                        startActivity(intent);
                    });
                } else {
                    Toast.makeText(ShipmentListActivity.this, "Failed to load shipments", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Shipment>> call, Throwable t) {
                Toast.makeText(ShipmentListActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}