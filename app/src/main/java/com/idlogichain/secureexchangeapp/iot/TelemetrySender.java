package com.idlogichain.secureexchangeapp.iot;

import android.content.Context;

import com.idlogichain.secureexchangeapp.models.TelemetryDto;
import com.idlogichain.secureexchangeapp.network.ApiClient;
import com.idlogichain.secureexchangeapp.network.ApiService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TelemetrySender {

    public static void send(Context context, String tracking, double lat, double lng) {

        TelemetryDto dto = new TelemetryDto();
        dto.trackingNumber = tracking;
        dto.latitude = lat;
        dto.longitude = lng;

        ApiService api = ApiClient.getClient(context).create(ApiService.class);

        api.sendTelemetry(dto).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
            }
        });
    }
}