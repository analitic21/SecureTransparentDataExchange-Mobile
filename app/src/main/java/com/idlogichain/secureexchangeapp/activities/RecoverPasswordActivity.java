package com.idlogichain.secureexchangeapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.idlogichain.secureexchangeapp.R;
import com.idlogichain.secureexchangeapp.models.ForgotPasswordRequest;
import com.idlogichain.secureexchangeapp.network.ApiClient;
import com.idlogichain.secureexchangeapp.network.ApiService;
import com.idlogichain.secureexchangeapp.utils.Logger;
import com.idlogichain.secureexchangeapp.utils.UiUtils;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RecoverPasswordActivity extends AppCompatActivity {

    private EditText identifierInput;
    private Button sendCodeButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recover_password);

        identifierInput = findViewById(R.id.identifierInput);
        sendCodeButton = findViewById(R.id.btnSendRecoveryCode);

        sendCodeButton.setOnClickListener(v -> sendRecoveryCode());
    }

    private void sendRecoveryCode() {
        String identifier = identifierInput.getText().toString().trim();

        if (identifier.isEmpty()) {
            UiUtils.showToast(this, "Enter email");
            return;
        }

        ForgotPasswordRequest request = new ForgotPasswordRequest();
        request.identifier = identifier;

        ApiService api = ApiClient.getClient(this).create(ApiService.class);

        Logger.debug("Sending recovery code request for: " + identifier);

        api.forgotPassword(request).enqueue(new Callback<Void>() {

            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Logger.debug("Recovery code sent successfully");
                    UiUtils.showToast(RecoverPasswordActivity.this, "Recovery code sent");

                    startActivity(new Intent(RecoverPasswordActivity.this, NewPasswordActivity.class));
                } else {
                    Logger.error("Failed to send recovery code. Response code: " + response.code());
                    UiUtils.showError(RecoverPasswordActivity.this, "Failed to send code");
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Logger.error("Network error while sending recovery code: " + t.getMessage());
                UiUtils.showError(RecoverPasswordActivity.this, "Network error: " + t.getMessage());
            }
        });
    }
}