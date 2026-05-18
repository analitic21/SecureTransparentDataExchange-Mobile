package com.idlogichain.secureexchangeapp.activities;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.idlogichain.secureexchangeapp.R;
import com.idlogichain.secureexchangeapp.models.TwoFactorSetupResponse;
import com.idlogichain.secureexchangeapp.models.TwoFactorVerifyRequest;
import com.idlogichain.secureexchangeapp.network.ApiClient;
import com.idlogichain.secureexchangeapp.network.ApiService;
import com.idlogichain.secureexchangeapp.utils.UiUtils;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TwoFactorSetupActivity extends AppCompatActivity {

    private ImageView qrImageView;
    private TextView manualKeyText;
    private EditText codeInput;
    private Button generateQrButton;
    private Button confirmButton;
    private ProgressBar progressBar;

    private ApiService api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_two_factor_setup);

        qrImageView = findViewById(R.id.qrImageView);
        manualKeyText = findViewById(R.id.manualKeyText);
        codeInput = findViewById(R.id.codeInput);
        generateQrButton = findViewById(R.id.generateQrButton);
        confirmButton = findViewById(R.id.confirmButton);
        progressBar = findViewById(R.id.progressBar);

        api = ApiClient.getClient(this).create(ApiService.class);

        generateQrButton.setOnClickListener(v -> setupTwoFactor());
        confirmButton.setOnClickListener(v -> confirmTwoFactor());
    }

    private void setupTwoFactor() {
        setLoading(true);

        api.setupTwoFactor().enqueue(new Callback<TwoFactorSetupResponse>() {
            @Override
            public void onResponse(Call<TwoFactorSetupResponse> call, Response<TwoFactorSetupResponse> response) {
                setLoading(false);

                if (response.isSuccessful() && response.body() != null) {
                    showQr(response.body().qrCodeBase64);
                    manualKeyText.setText("Key: " + response.body().manualKey);
                    manualKeyText.setVisibility(View.VISIBLE);
                    confirmButton.setEnabled(true);
                } else {
                    UiUtils.showError(TwoFactorSetupActivity.this, "Failed to generate QR");
                }
            }

            @Override
            public void onFailure(Call<TwoFactorSetupResponse> call, Throwable t) {
                setLoading(false);
                UiUtils.showError(TwoFactorSetupActivity.this, "Network error");
            }
        });
    }

    private void confirmTwoFactor() {
        String code = codeInput.getText().toString().trim();

        if (code.length() != 6) {
            UiUtils.showError(this, "Enter 6-digit code");
            return;
        }

        setLoading(true);

        api.confirmTwoFactor(new TwoFactorVerifyRequest(code)).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                setLoading(false);

                if (response.isSuccessful()) {
                    UiUtils.showToast(TwoFactorSetupActivity.this, "2FA enabled");
                    finish();
                } else {
                    UiUtils.showError(TwoFactorSetupActivity.this, "Invalid code");
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                setLoading(false);
                UiUtils.showError(TwoFactorSetupActivity.this, "Network error");
            }
        });
    }

    private void showQr(String base64) {
        byte[] decoded = Base64.decode(base64, Base64.DEFAULT);
        Bitmap bitmap = BitmapFactory.decodeByteArray(decoded, 0, decoded.length);

        qrImageView.setImageBitmap(bitmap);
        qrImageView.setVisibility(View.VISIBLE);
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        generateQrButton.setEnabled(!loading);
        confirmButton.setEnabled(!loading);
    }
}