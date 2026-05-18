package com.idlogichain.secureexchangeapp.network;

import com.idlogichain.secureexchangeapp.models.Address;
import com.idlogichain.secureexchangeapp.models.City;
import com.idlogichain.secureexchangeapp.models.Country;
import com.idlogichain.secureexchangeapp.models.FeedbackRequest;
import com.idlogichain.secureexchangeapp.models.ForgotPasswordRequest;
import com.idlogichain.secureexchangeapp.models.GeoFenceZone;
import com.idlogichain.secureexchangeapp.models.IoTDevice;
import com.idlogichain.secureexchangeapp.models.LoginRequest;
import com.idlogichain.secureexchangeapp.models.LoginResponse;
import com.idlogichain.secureexchangeapp.models.NewPasswordRequest;
import com.idlogichain.secureexchangeapp.models.Parcel;
import com.idlogichain.secureexchangeapp.models.PostalCode;
import com.idlogichain.secureexchangeapp.models.RegisterUserRequest;
import com.idlogichain.secureexchangeapp.models.ScanRequest;
import com.idlogichain.secureexchangeapp.models.Shipment;
import com.idlogichain.secureexchangeapp.models.StatusUpdateRequest;
import com.idlogichain.secureexchangeapp.models.TelemetryDto;
import com.idlogichain.secureexchangeapp.models.TwoFactorLoginRequest;
import com.idlogichain.secureexchangeapp.models.TwoFactorSetupResponse;
import com.idlogichain.secureexchangeapp.models.TwoFactorVerifyRequest;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // =========================
    // AUTH
    // =========================

    @POST("login/authenticate")
    Call<LoginResponse> login(@Body LoginRequest request);

    @POST("2fa/verify")
    Call<LoginResponse> verifyTwoFactor(@Body TwoFactorLoginRequest request);

    @POST("register")
    Call<ResponseBody> register(@Body RegisterUserRequest request);
    @POST("2fa/setup")
    Call<TwoFactorSetupResponse> setupTwoFactor();

    @POST("2fa/confirm")
    Call<Void> confirmTwoFactor(@Body TwoFactorVerifyRequest request);
    // =========================
    // LOCATION
    // =========================
    @POST("2fa/disable")
    Call<Void> disableTwoFactor();
    @GET("country")
    Call<List<Country>> getCountries();

    @GET("city/country/{id}")
    Call<List<City>> getCities(@Path("id") int countryId);

    @GET("postalcode/city/{id}")
    Call<List<PostalCode>> getPostalCodes(@Path("id") int cityId);

    @GET("address/postalcode/{id}")
    Call<List<Address>> getAddresses(@Path("id") int postalCodeId);

    // =========================
    // IOT / MAP
    // =========================

    @GET("iotdevice")
    Call<List<IoTDevice>> getDevices();

    @GET("geofence")
    Call<List<GeoFenceZone>> getZones();

    @GET("iotdevice/{id}/export")
    Call<ResponseBody> exportRoute(@Path("id") int id);

    @POST("iotdevice/telemetry")
    Call<Void> sendTelemetry(@Body TelemetryDto dto);

    // =========================
    // PARCEL
    // =========================

    @GET("parcel/{id}")
    Call<Parcel> getParcelById(@Path("id") int id);

    @GET("parcel")
    Call<List<Parcel>> getAllParcels();

    @POST("parcel")
    Call<Parcel> createParcel(@Body Parcel parcel);

    @PUT("parcel/{id}")
    Call<ResponseBody> updateParcel(@Path("id") int id, @Body Parcel parcel);

    @DELETE("parcel/{id}")
    Call<ResponseBody> deleteParcel(@Path("id") int id);

    @POST("parcel/update-status")
    Call<Void> updateParcelStatus(@Body StatusUpdateRequest request);

    @POST("parcel/scan")
    Call<Void> scanParcel(@Body ScanRequest request);

    @POST("TrackingNumbers/scan")
    Call<Void> scanQr(@Query("code") String code);

    // =========================
    // SHIPMENT
    // =========================



    @GET("shipment/{id}")
    Call<Shipment> getShipmentById(@Path("id") int id);

    @POST("shipment")
    Call<ResponseBody> createShipment(@Body Shipment shipment);
    @GET("shipment/my")
    Call<List<Shipment>> getMyShipments();
    @PUT("shipment/{id}")
    Call<ResponseBody> updateShipment(@Path("id") int id, @Body Shipment shipment);

    @GET("shipment/search/{trackingNumber}")
    Call<Shipment> searchShipment(@Path("trackingNumber") String trackingNumber);

    @GET("shipment/search")
    Call<Shipment> searchShipmentByTracking(@Query("trackingNumber") String trackingNumber);

    @DELETE("shipment/{id}")
    Call<ResponseBody> deleteShipment(@Path("id") int id);

    // =========================
    // PASSWORD / FEEDBACK
    // =========================

    @POST("password/forgot")
    Call<Void> forgotPassword(@Body ForgotPasswordRequest request);

    @POST("password/reset")
    Call<Void> resetPassword(@Body NewPasswordRequest request);

    @POST("feedback")
    Call<Void> submitFeedback(@Body FeedbackRequest request);



}