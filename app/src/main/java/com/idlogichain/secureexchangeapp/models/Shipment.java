package com.idlogichain.secureexchangeapp.models;

import com.google.gson.annotations.SerializedName;

public class Shipment {

    @SerializedName("id")
    public int id;

    @SerializedName("trackingNumber")
    public String trackingNumber;

    @SerializedName("status")
    public String status;

    @SerializedName("paymentStatus")
    public String paymentStatus;

    @SerializedName("createdAt")
    public String createdAt;
}