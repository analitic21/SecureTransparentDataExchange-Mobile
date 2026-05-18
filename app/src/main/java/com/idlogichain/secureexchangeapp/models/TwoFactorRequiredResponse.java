package com.idlogichain.secureexchangeapp.models;

import com.google.gson.annotations.SerializedName;

public class TwoFactorRequiredResponse {

    @SerializedName("requiresTwoFactor")
    public boolean requiresTwoFactor;

    @SerializedName("userId")
    public int userId;

    @SerializedName("message")
    public String message;
}