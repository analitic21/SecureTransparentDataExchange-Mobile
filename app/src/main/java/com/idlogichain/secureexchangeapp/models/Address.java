package com.idlogichain.secureexchangeapp.models;

import com.google.gson.annotations.SerializedName;

public class Address {

    @SerializedName("id")
    public int id;

    @SerializedName("street")
    public String street;

    @SerializedName("postalCodeId")
    public int postalCodeId;

    @SerializedName("postalCode")
    public String postalCode;

    @SerializedName("cityId")
    public int cityId;

    @SerializedName("countryId")
    public int countryId;

    @SerializedName("latitude")
    public Double latitude;

    @SerializedName("longitude")
    public Double longitude;

    @Override
    public String toString() {
        if (street == null) {
            return "";
        }

        if (postalCode != null && !postalCode.isEmpty()) {
            return street + " (" + postalCode + ")";
        }

        return street;
    }
}