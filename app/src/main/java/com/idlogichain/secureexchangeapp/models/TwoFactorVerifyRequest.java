package com.idlogichain.secureexchangeapp.models;

public class TwoFactorVerifyRequest {
    public String code;

    public TwoFactorVerifyRequest(String code) {
        this.code = code;
    }
}