package com.idlogichain.secureexchangeapp.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.location.Location;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

public class LocationHelper {

    private final FusedLocationProviderClient client;

    public interface LocationCallback {
        void onLocation(Location location);
    }

    public LocationHelper(Context context) {
        client = LocationServices.getFusedLocationProviderClient(context);
    }

    @SuppressLint("MissingPermission")
    public void getLastLocation(LocationCallback callback) {
        client.getLastLocation()
                .addOnSuccessListener(callback::onLocation)
                .addOnFailureListener(e -> callback.onLocation(null));
    }
}