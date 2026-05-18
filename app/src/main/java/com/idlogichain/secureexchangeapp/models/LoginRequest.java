package com.idlogichain.secureexchangeapp.models;

import com.google.gson.annotations.SerializedName;

public class LoginRequest {

    @SerializedName("email")
    public String email;

    @SerializedName("username")
    public String username;

    @SerializedName("password")
    public String password;
}