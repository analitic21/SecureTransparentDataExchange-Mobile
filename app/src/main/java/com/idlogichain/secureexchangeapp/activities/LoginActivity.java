package com.idlogichain.secureexchangeapp.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;

import com.idlogichain.secureexchangeapp.R;
import com.idlogichain.secureexchangeapp.models.LoginRequest;
import com.idlogichain.secureexchangeapp.models.LoginResponse;
import com.idlogichain.secureexchangeapp.network.ApiClient;
import com.idlogichain.secureexchangeapp.network.ApiService;
import com.idlogichain.secureexchangeapp.utils.Logger;
import com.idlogichain.secureexchangeapp.utils.TokenStorage;
import com.idlogichain.secureexchangeapp.utils.UiUtils;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText emailInput;
    private EditText passwordInput;
    private Button loginButton;
    private Button goRegisterButton;
    private Button forgotPasswordButton;
    private Button feedbackButton;
    private Button privacyButton;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        emailInput = findViewById(R.id.email);
        passwordInput = findViewById(R.id.password);
        loginButton = findViewById(R.id.login);
        progressBar = findViewById(R.id.progressBar);

        goRegisterButton = findViewById(R.id.btnGoRegister);
        forgotPasswordButton = findViewById(R.id.btnForgotPassword);
        feedbackButton = findViewById(R.id.btnFeedback);
        privacyButton = findViewById(R.id.btnPrivacy);

        String token = TokenStorage.getToken(this);
        if (token != null && !token.trim().isEmpty()) {
            Logger.debug("User already logged in, opening main screen");
            openMain();
            return;
        }

        loginButton.setOnClickListener(v -> attemptLogin());

        goRegisterButton.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegistrationActivity.class))
        );

        forgotPasswordButton.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RecoverPasswordActivity.class))
        );

        feedbackButton.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, FeedbackActivity.class))
        );

        privacyButton.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("https://sites.google.com/view/idlogichainpc/privacy"));
            startActivity(intent);
        });
    }

    private void attemptLogin() {
        String identifier = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (identifier.isEmpty() || password.isEmpty()) {
            Logger.error("Login failed: empty fields");
            UiUtils.showToast(this, "Please fill all fields");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        loginButton.setEnabled(false);

        Logger.debug("Login request started for: " + identifier);

        LoginRequest req = new LoginRequest();
        if (identifier.contains("@")) {
            req.email = identifier;
        } else {
            req.username = identifier;
        }
        req.password = password;

        ApiService api = ApiClient.getPublicClient().create(ApiService.class);

        api.login(req).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                progressBar.setVisibility(View.GONE);
                loginButton.setEnabled(true);

                LoginResponse body = response.body();

                if (response.isSuccessful() && body != null) {
                    if (body.token != null && !body.token.trim().isEmpty()) {
                        Logger.debug("Login successful");
                        TokenStorage.saveToken(LoginActivity.this, body.token);
                        UiUtils.showToast(LoginActivity.this, "Login successful");
                        openMain();
                        return;
                    }
                }

                if (response.code() == 401) {
                    try {
                        String errorJson = response.errorBody() != null
                                ? response.errorBody().string()
                                : "";

                        Logger.debug("401 response body: " + errorJson);

                        com.google.gson.Gson gson = new com.google.gson.Gson();
                        LoginResponse errorBody = gson.fromJson(errorJson, LoginResponse.class);

                        if (errorBody != null && errorBody.requiresTwoFactor && errorBody.userId > 0) {
                            Logger.debug("2FA required, opening verification screen");

                            Intent intent = new Intent(LoginActivity.this, TwoFactorActivity.class);
                            intent.putExtra("userId", errorBody.userId);
                            startActivity(intent);
                            return;
                        }

                        String errorMessage =
                                errorBody != null && errorBody.message != null && !errorBody.message.isEmpty()
                                        ? errorBody.message
                                        : "Invalid credentials";

                        UiUtils.showError(LoginActivity.this, errorMessage);
                        return;

                    } catch (Exception e) {
                        Logger.error("Failed to parse 401 response: " + e.getMessage());
                        UiUtils.showError(LoginActivity.this, "Unauthorized");
                        return;
                    }
                }

                String errorMessage = "Login failed";
                try {
                    if (response.errorBody() != null) {
                        errorMessage = response.errorBody().string();
                    } else if (body != null && body.message != null && !body.message.isEmpty()) {
                        errorMessage = body.message;
                    } else {
                        errorMessage = "Login failed: " + response.code();
                    }
                } catch (Exception e) {
                    Logger.error("Failed to parse login error: " + e.getMessage());
                }

                Logger.error("Login failed with code: " + response.code() + " message: " + errorMessage);
                UiUtils.showError(LoginActivity.this, errorMessage);
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                loginButton.setEnabled(true);

                Logger.error("Network error: " + t.getMessage());
                UiUtils.showError(LoginActivity.this, "Network error: " + t.getMessage());
            }
        });
    }

    private void openMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}