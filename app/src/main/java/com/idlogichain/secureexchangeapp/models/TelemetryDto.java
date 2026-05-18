package com.idlogichain.secureexchangeapp.models;

public class TelemetryDto {
    public String trackingNumber;
    public double latitude;
    public double longitude;

    public TelemetryDto() {
    }

    public TelemetryDto(String trackingNumber, double latitude, double longitude) {
        this.trackingNumber = trackingNumber;
        this.latitude = latitude;
        this.longitude = longitude;
    }
}