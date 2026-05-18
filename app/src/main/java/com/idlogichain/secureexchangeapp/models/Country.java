package com.idlogichain.secureexchangeapp.models;

import com.google.gson.annotations.SerializedName;

public class Country {

    @SerializedName("id")
    public int id;

    @SerializedName("name")
    public String name;

    @Override
    public String toString() {
        return name != null ? name : "";
    }
}