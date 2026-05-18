package com.idlogichain.secureexchangeapp.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.idlogichain.secureexchangeapp.R;
import com.idlogichain.secureexchangeapp.models.NewPasswordRequest;
import com.idlogichain.secureexchangeapp.network.ApiClient;
import com.idlogichain.secureexchangeapp.network.ApiService;
import com.idlogichain.secureexchangeapp.utils.Logger;
import com.idlogichain.secureexchangeapp.utils.UiUtils;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NewPasswordActivity extends AppCompatActivity {

    private EditText codeInput;
    private EditText newPasswordInput;
    private Button resetButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_password);

        codeInput = findViewById(R.id.codeInput);
        newPasswordInput = findViewById(R.id.passwordInput);
        resetButton = findViewById(R.id.btnConfirmPassword);

        resetButton.setOnClickListener(v -> resetPassword());
    }

    private void resetPassword() {

        String code = codeInput.getText().toString().trim();
        String newPassword = newPasswordInput.getText().toString().trim();

        if (code.isEmpty() || newPassword.isEmpty()) {
            UiUtils.showToast(this, "Fill all fields");
            return;
        }

        NewPasswordRequest request = new NewPasswordRequest();
        request.code = code;
        request.newPassword = newPassword;

        ApiService api = ApiClient.getClient(this).create(ApiService.class);

        api.resetPassword(request).enqueue(new Callback<Void>() {

            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Logger.debug("Password reset successful");
                    UiUtils.showToast(NewPasswordActivity.this, "Password updated");
                    finish();
                } else {
                    Toast.makeText(NewPasswordActivity.this, "Invalid code", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Logger.error("Invalid or expired reset code");
                UiUtils.showError(NewPasswordActivity.this, "Invalid code");
            }
        });
    }
}