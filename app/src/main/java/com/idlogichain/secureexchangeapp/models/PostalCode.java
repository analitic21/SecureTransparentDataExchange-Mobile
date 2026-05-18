package com.idlogichain.secureexchangeapp.models;

import com.google.gson.annotations.SerializedName;

public class PostalCode {

    @SerializedName("id")
    public int id;

    @SerializedName("code")
    public String code;

    @Override
    public String toString() {
        return code != null ? code : "";
    }
}