package com.idlogichain.secureexchangeapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.idlogichain.secureexchangeapp.R;
import com.idlogichain.secureexchangeapp.models.IoTDevice;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DevicesAdapter extends RecyclerView.Adapter<DevicesAdapter.ViewHolder> {

    private final List<IoTDevice> devices;
    private final Context context;

    public DevicesAdapter(List<IoTDevice> devices, Context context) {
        this.devices = devices;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_device, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        IoTDevice d = devices.get(position);

        // Tracking
        h.tracking.setText("Tracking: " + d.trackingNumber);

        // Coordinates (double → всегда есть значение)
        h.coords.setText("Lat/Lng: " + d.latitude + ", " + d.longitude);

        // 🔥 Online / Offline логика
        boolean isOnline = isDeviceOnline(d.lastUpdated);

        h.status.setText(isOnline ? "Online" : "Offline");
    }

    @Override
    public int getItemCount() {
        return devices != null ? devices.size() : 0;
    }

    // =========================
    // ONLINE CHECK
    // =========================
    private boolean isDeviceOnline(String lastUpdated) {
        if (lastUpdated == null || lastUpdated.isEmpty())
            return false;

        try {
            // формат из ASP.NET: 2025-01-01T12:00:00
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
            Date last = sdf.parse(lastUpdated);

            long diff = new Date().getTime() - last.getTime();

            // 2 минуты как на сервере
            return diff < (2 * 60 * 1000);

        } catch (ParseException e) {
            return false;
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tracking, coords, status;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tracking = itemView.findViewById(R.id.txtTracking);
            coords = itemView.findViewById(R.id.txtCoords);
            status = itemView.findViewById(R.id.txtStatus);
        }
    }
}