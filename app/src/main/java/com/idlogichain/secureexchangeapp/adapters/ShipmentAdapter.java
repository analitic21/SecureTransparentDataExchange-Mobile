package com.idlogichain.secureexchangeapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.idlogichain.secureexchangeapp.R;
import com.idlogichain.secureexchangeapp.models.Shipment;

import java.util.List;

public class ShipmentAdapter extends BaseAdapter {

    private final Context context;
    private final List<Shipment> shipments;

    public ShipmentAdapter(Context context, List<Shipment> shipments) {
        this.context = context;
        this.shipments = shipments;
    }

    @Override
    public int getCount() {
        return shipments != null ? shipments.size() : 0;
    }

    @Override
    public Object getItem(int position) {
        return shipments.get(position);
    }

    @Override
    public long getItemId(int position) {
        return shipments.get(position).id;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_shipment, parent, false);
        }

        Shipment s = shipments.get(position);

        TextView tracking = convertView.findViewById(R.id.itemShipmentTracking);
        TextView status = convertView.findViewById(R.id.itemShipmentStatus);
        TextView created = convertView.findViewById(R.id.itemShipmentCreated);

        // SAFE values (avoid null crashes)
        tracking.setText("Tracking: " + safe(s.trackingNumber));
        status.setText("Status: " + safe(s.status));
        created.setText("Created: " + formatDate(s.createdAt));

        return convertView;
    }

    // 🔒 Avoid null
    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "—" : value;
    }

    // 🎯 Optional: shorten date
    private String formatDate(String date) {
        if (date == null) return "—";

        // example: 2025-01-01T10:00:00 → 2025-01-01
        if (date.contains("T")) {
            return date.split("T")[0];
        }
        return date;
    }
}