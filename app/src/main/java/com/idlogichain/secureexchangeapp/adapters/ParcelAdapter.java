package com.idlogichain.secureexchangeapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.idlogichain.secureexchangeapp.R;
import com.idlogichain.secureexchangeapp.models.Parcel;

import java.util.List;

public class ParcelAdapter extends BaseAdapter {

    private final Context context;
    private final List<Parcel> parcels;

    public ParcelAdapter(Context context, List<Parcel> parcels) {
        this.context = context;
        this.parcels = parcels;
    }

    @Override
    public int getCount() {
        return parcels != null ? parcels.size() : 0;
    }

    @Override
    public Object getItem(int position) {
        return parcels.get(position);
    }

    @Override
    public long getItemId(int position) {
        return parcels.get(position).id;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.parcel_item, parent, false);
        }

        Parcel p = parcels.get(position);

        TextView tracking = convertView.findViewById(R.id.itemTracking);
        TextView status = convertView.findViewById(R.id.itemStatus);
        TextView route = convertView.findViewById(R.id.itemRoute);

// Safe output (no nulls)
        tracking.setText("Tracking: " + safe(p.trackingNumber));
        status.setText("Status: " + safe(p.status));

// 🔥 IMPORTANT — use sender/receiver
        route.setText(safe(p.sender) + " → " + safe(p.receiver));

        return convertView;
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "—" : value;
    }
}