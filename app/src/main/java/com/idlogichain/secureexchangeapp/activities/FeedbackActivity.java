package com.idlogichain.secureexchangeapp.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.idlogichain.secureexchangeapp.R;
import com.idlogichain.secureexchangeapp.models.FeedbackRequest;
import com.idlogichain.secureexchangeapp.network.ApiClient;
import com.idlogichain.secureexchangeapp.network.ApiService;
import com.idlogichain.secureexchangeapp.utils.Logger;
import com.idlogichain.secureexchangeapp.utils.UiUtils;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FeedbackActivity extends AppCompatActivity {

    private EditText nameInput;
    private EditText emailInput;
    private EditText messageInput;
    private Button submitFeedbackButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback);

        nameInput = findViewById(R.id.feedbackName);
        emailInput = findViewById(R.id.feedbackEmail);
        messageInput = findViewById(R.id.feedbackMessage);
        submitFeedbackButton = findViewById(R.id.btnSubmitFeedback);

        submitFeedbackButton.setOnClickListener(v -> submitFeedback());
    }

    private void submitFeedback() {
        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String message = messageInput.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || message.isEmpty()) {
            UiUtils.showToast(this, "Fill all fields");
            return;
        }

        FeedbackRequest request = new FeedbackRequest();
        request.name = name;
        request.email = email;
        request.message = message;

        ApiService api = ApiClient.getClient(this).create(ApiService.class);

        api.submitFeedback(request).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Logger.debug("Feedback sent successfully");
                    UiUtils.showToast(FeedbackActivity.this, "Feedback sent");
                    finish();
                } else {
                    Toast.makeText(FeedbackActivity.this, "Failed to send feedback", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Logger.error("Feedback error: " + t.getMessage());
                UiUtils.showError(FeedbackActivity.this, "Network error: " + t.getMessage());
            }
        });
    }
}
