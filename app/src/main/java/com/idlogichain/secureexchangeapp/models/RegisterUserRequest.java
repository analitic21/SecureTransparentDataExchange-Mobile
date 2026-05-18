package com.idlogichain.secureexchangeapp.models;

import com.google.gson.annotations.SerializedName;

public class RegisterUserRequest {

    @SerializedName("username")
    public String username;

    @SerializedName("email")
    public String email;

    @SerializedName("password")
    public String password;

    @SerializedName("name")
    public String name;

    @SerializedName("lastName")
    public String lastName;

    @SerializedName("userType")
    public int userType;

    @SerializedName("phoneNumber")
    public String phoneNumber;

    @SerializedName("dateOfBirth")
    public String dateOfBirth;

    @SerializedName("cityId")
    public Integer cityId;

    @SerializedName("countryId")
    public Integer countryId;

    @SerializedName("postalCodeId")
    public Integer postalCodeId;

    @SerializedName("addressId")
    public Integer addressId;

    @SerializedName("companyName")
    public String companyName;

    @SerializedName("taxId")
    public String taxId;

    @SerializedName("registrationNumber")
    public String registrationNumber;

    @SerializedName("contactPerson")
    public String contactPerson;

    @SerializedName("contactPosition")
    public String contactPosition;

    @SerializedName("companyPhone")
    public String companyPhone;

    @SerializedName("manualCity")
    public String manualCity;

    @SerializedName("manualCountry")
    public String manualCountry;

    @SerializedName("manualPostalCode")
    public String manualPostalCode;

    @SerializedName("manualAddress")
    public String manualAddress;

    @SerializedName("agreeToTerms")
    public boolean agreeToTerms = true;

    @SerializedName("agreementVersion")
    public String agreementVersion = "1.0";
}