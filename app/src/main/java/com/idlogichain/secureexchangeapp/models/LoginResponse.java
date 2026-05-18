package com.idlogichain.secureexchangeapp.models;

import com.google.gson.annotations.SerializedName;

public class LoginResponse {

    @SerializedName("token")
    public String token;

    @SerializedName("id")
    public int id;

    @SerializedName("email")
    public String email;

    @SerializedName("userName") // ВАЖНО
    public String userName;

    @SerializedName("role")
    public String role;

    @SerializedName("userType")
    public int userType;

    @SerializedName("requiresTwoFactor")
    public boolean requiresTwoFactor;

    @SerializedName("userId")
    public int userId;

    @SerializedName("message")
    public String message;
}