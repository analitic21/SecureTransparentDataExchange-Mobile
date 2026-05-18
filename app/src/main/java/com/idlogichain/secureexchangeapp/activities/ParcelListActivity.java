package com.idlogichain.secureexchangeapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.idlogichain.secureexchangeapp.R;
import com.idlogichain.secureexchangeapp.adapters.ParcelAdapter;
import com.idlogichain.secureexchangeapp.models.Parcel;
import com.idlogichain.secureexchangeapp.network.ApiClient;
import com.idlogichain.secureexchangeapp.network.ApiService;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ParcelListActivity extends AppCompatActivity {

    private ListView listView;
    private Button reload;
    private TextView emptyText;

    private List<Parcel> parcels = new ArrayList<>();
    private ParcelAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parcel_list);

        listView = findViewById(R.id.parcelList);
        reload = findViewById(R.id.btnReload);
        emptyText = findViewById(R.id.emptyText);

        adapter = new ParcelAdapter(this, parcels);
        listView.setAdapter(adapter);

        loadParcels();

        reload.setOnClickListener(v -> loadParcels());

        listView.setOnItemClickListener((parent, view, position, id) -> {
            if (parcels == null || parcels.isEmpty()) return;

            Parcel p = parcels.get(position);

            Intent i = new Intent(this, ParcelDetailsActivity.class);
            i.putExtra("parcelId", p.id);
            startActivity(i);
        });
    }

    private void loadParcels() {
        ApiService api = ApiClient.getClient(this).create(ApiService.class);

        emptyText.setVisibility(View.GONE);
        listView.setVisibility(View.VISIBLE);

        api.getAllParcels().enqueue(new Callback<List<Parcel>>() {
            @Override
            public void onResponse(Call<List<Parcel>> call, Response<List<Parcel>> response) {

                if (!response.isSuccessful()) {
                    showError("Error: " + response.code());
                    return;
                }

                List<Parcel> result = response.body();

                if (result == null || result.isEmpty()) {
                    showEmpty("No parcels found");
                    return;
                }

                parcels.clear();
                parcels.addAll(result);

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(Call<List<Parcel>> call, Throwable t) {
                showError("Network error: " + t.getMessage());
            }
        });
    }

    private void showEmpty(String message) {
        listView.setVisibility(View.GONE);
        emptyText.setVisibility(View.VISIBLE);
        emptyText.setText(message);
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        showEmpty(message);
    }
}