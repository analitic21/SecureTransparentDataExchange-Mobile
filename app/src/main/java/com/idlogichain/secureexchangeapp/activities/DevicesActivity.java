package com.idlogichain.secureexchangeapp.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.idlogichain.secureexchangeapp.R;
import com.idlogichain.secureexchangeapp.adapters.DevicesAdapter;
import com.idlogichain.secureexchangeapp.models.IoTDevice;
import com.idlogichain.secureexchangeapp.network.ApiClient;
import com.idlogichain.secureexchangeapp.network.ApiService;
import com.idlogichain.secureexchangeapp.utils.Logger;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DevicesActivity extends AppCompatActivity {

    private RecyclerView recycler;
    private SwipeRefreshLayout swipe;
    private TextView emptyText;

    private DevicesAdapter adapter;
    private ApiService api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_devices);

        recycler = findViewById(R.id.devicesRecycler);
        swipe = findViewById(R.id.swipeRefresh);
        emptyText = findViewById(R.id.emptyDevicesText);

        api = ApiClient.getClient(this).create(ApiService.class);

        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DevicesAdapter(new ArrayList<>(), this);
        recycler.setAdapter(adapter);

        swipe.setOnRefreshListener(this::loadDevices);

        loadDevices();
    }

    private void loadDevices() {
        swipe.setRefreshing(true);
        emptyText.setVisibility(View.GONE);
        recycler.setVisibility(View.VISIBLE);

        api.getDevices().enqueue(new Callback<List<IoTDevice>>() {
            @Override
            public void onResponse(Call<List<IoTDevice>> call, Response<List<IoTDevice>> response) {
                swipe.setRefreshing(false);

                if (!response.isSuccessful()) {
                    Logger.error("Devices load failed. Code: " + response.code());
                    Toast.makeText(DevicesActivity.this,
                            "Failed to load devices: " + response.code(),
                            Toast.LENGTH_SHORT).show();
                    showEmptyState("Failed to load devices");
                    return;
                }

                List<IoTDevice> devices = response.body();

                if (devices == null || devices.isEmpty()) {
                    Logger.debug("Devices list is empty");
                    showEmptyState("No IoT devices found");
                    return;
                }

                Logger.debug("Loaded devices count: " + devices.size());
                adapter = new DevicesAdapter(devices, DevicesActivity.this);
                recycler.setAdapter(adapter);
                recycler.setVisibility(View.VISIBLE);
                emptyText.setVisibility(View.GONE);
            }

            @Override
            public void onFailure(Call<List<IoTDevice>> call, Throwable t) {
                swipe.setRefreshing(false);
                Logger.error("Devices load network error: " + t.getMessage());
                Toast.makeText(DevicesActivity.this,
                        "Network error: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
                showEmptyState("Network error");
            }
        });
    }

    private void showEmptyState(String message) {
        recycler.setVisibility(View.GONE);
        emptyText.setVisibility(View.VISIBLE);
        emptyText.setText(message);
    }
}