package com.idlogichain.secureexchangeapp.models;

import com.google.gson.annotations.SerializedName;

public class City {

    @SerializedName("id")
    public int id;

    @SerializedName("name")
    public String name;

    @SerializedName("countryId")
    public int countryId;

    @Override
    public String toString() {
        return name != null ? name : "";
    }
}