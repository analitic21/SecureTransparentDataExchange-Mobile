package com.idlogichain.secureexchangeapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;

import com.idlogichain.secureexchangeapp.R;
import com.idlogichain.secureexchangeapp.models.LoginResponse;
import com.idlogichain.secureexchangeapp.models.TwoFactorLoginRequest;
import com.idlogichain.secureexchangeapp.network.ApiClient;
import com.idlogichain.secureexchangeapp.network.ApiService;
import com.idlogichain.secureexchangeapp.utils.Logger;
import com.idlogichain.secureexchangeapp.utils.TokenStorage;
import com.idlogichain.secureexchangeapp.utils.UiUtils;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TwoFactorActivity extends AppCompatActivity {

    private EditText codeInput;
    private Button verifyButton;
    private ProgressBar progressBar;

    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_two_factor);

        codeInput = findViewById(R.id.codeInput);
        verifyButton = findViewById(R.id.verifyButton);
        progressBar = findViewById(R.id.progressBar);

        userId = getIntent().getIntExtra("userId", 0);

        if (userId <= 0) {
            UiUtils.showError(this, "Invalid user ID for 2FA");
            finish();
            return;
        }

        verifyButton.setOnClickListener(v -> verifyCode());
    }

    private void verifyCode() {
        String code = codeInput.getText().toString().trim();

        if (code.isEmpty()) {
            UiUtils.showToast(this, "Enter 2FA code");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        verifyButton.setEnabled(false);

        TwoFactorLoginRequest request = new TwoFactorLoginRequest();
        request.userId = userId;
        request.code = code;

        // IMPORTANT: 2FA verify should use PUBLIC client
        ApiService api = ApiClient.getPublicClient().create(ApiService.class);

        api.verifyTwoFactor(request).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                progressBar.setVisibility(View.GONE);
                verifyButton.setEnabled(true);

                LoginResponse body = response.body();

                if (response.isSuccessful() && body != null && body.token != null && !body.token.trim().isEmpty()) {
                    Logger.debug("2FA verification successful");
                    TokenStorage.saveToken(TwoFactorActivity.this, body.token);
                    UiUtils.showToast(TwoFactorActivity.this, "Login successful");

                    Intent intent = new Intent(TwoFactorActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                    return;
                }

                String errorMessage = "Invalid 2FA code";
                try {
                    if (body != null && body.message != null && !body.message.trim().isEmpty()) {
                        errorMessage = body.message;
                    } else if (response.errorBody() != null) {
                        errorMessage = response.errorBody().string();
                    }
                } catch (Exception e) {
                    Logger.error("Failed to parse 2FA error: " + e.getMessage());
                }

                UiUtils.showError(TwoFactorActivity.this, errorMessage);
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                verifyButton.setEnabled(true);

                Logger.error("2FA network error: " + t.getMessage());
                UiUtils.showError(TwoFactorActivity.this, "Network error: " + t.getMessage());
            }
        });
    }
}