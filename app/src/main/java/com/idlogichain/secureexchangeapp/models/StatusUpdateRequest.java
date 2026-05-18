package com.idlogichain.secureexchangeapp.models;

public class StatusUpdateRequest {

    public int parcelId;
    public String status;

    public StatusUpdateRequest(int parcelId, String status) {
        this.parcelId = parcelId;
        this.status = status;
    }
}