package com.idlogichain.secureexchangeapp.models;

import com.google.gson.annotations.SerializedName;

public class Parcel {

    @SerializedName("id")
    public int id;

    @SerializedName("trackingNumber")
    public String trackingNumber;

    @SerializedName("sender")
    public String sender;

    @SerializedName("receiver")
    public String receiver;

    @SerializedName("status")
    public String status;

    @SerializedName("createdAt")
    public String createdAt;

    @SerializedName("updatedAt")
    public String updatedAt;

    @SerializedName("shipment")
    public Shipment shipment;
}