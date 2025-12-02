package com.ron.gamecatalog.ui.details;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Window;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.ron.gamecatalog.R;
import com.ron.gamecatalog.data.api.ApiService;
import com.ron.gamecatalog.data.api.RetrofitClient;
import com.ron.gamecatalog.data.model.ApiResponse;
import com.ron.gamecatalog.data.model.Review;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * WriteReviewDialog - Диалог для написания отзыва
 */
public class WriteReviewDialog extends Dialog {

    private int gameId;
    private OnReviewSubmittedListener listener;

    private RatingBar ratingBar;
    private TextView ratingValue, charCounter;
    private TextInputEditText reviewInput;
    private MaterialButton cancelButton, submitButton;

    private ApiService apiService;

    public interface OnReviewSubmittedListener {
        void onReviewSubmitted();
    }

    public WriteReviewDialog(@NonNull Context context, int gameId, OnReviewSubmittedListener listener) {
        super(context);
        this.gameId = gameId;
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_write_review);

        apiService = RetrofitClient.getInstance(getContext()).getApiService();

        initViews();
        setupListeners();
    }

    private void initViews() {
        ratingBar = findViewById(R.id.ratingBar);
        ratingValue = findViewById(R.id.ratingValue);
        charCounter = findViewById(R.id.charCounter);
        reviewInput = findViewById(R.id.reviewInput);
        cancelButton = findViewById(R.id.cancelButton);
        submitButton = findViewById(R.id.submitButton);
    }

    private void setupListeners() {
        // Rating bar listener
        ratingBar.setOnRatingBarChangeListener((ratingBar, rating, fromUser) -> {
            ratingValue.setText(String.format("%.1f", rating));
        });

        // Character counter
        reviewInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                charCounter.setText(String.format("%d/500", s.length()));
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        // Cancel button
        cancelButton.setOnClickListener(v -> dismiss());

        // Submit button
        submitButton.setOnClickListener(v -> submitReview());
    }

    private void submitReview() {
        float rating = ratingBar.getRating();
        String reviewText = reviewInput.getText().toString().trim();

        // Validation
        if (rating == 0) {
            Toast.makeText(getContext(), "Please provide a rating", Toast.LENGTH_SHORT).show();
            return;
        }

        if (reviewText.isEmpty()) {
            Toast.makeText(getContext(), "Please write a review", Toast.LENGTH_SHORT).show();
            return;
        }

        if (reviewText.length() < 10) {
            Toast.makeText(getContext(), "Review must be at least 10 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        // Disable button while submitting
        submitButton.setEnabled(false);
        submitButton.setText("Submitting...");

        // Create Review object
        Review review = new Review(gameId, rating, reviewText);

        // Submit review
        apiService.createReview(gameId, review).enqueue(new Callback<ApiResponse<ApiService.ReviewResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<ApiService.ReviewResponse>> call, Response<ApiResponse<ApiService.ReviewResponse>> response) {
                submitButton.setEnabled(true);
                submitButton.setText("Submit");

                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(getContext(), "Review submitted successfully!", Toast.LENGTH_SHORT).show();
                    if (listener != null) {
                        listener.onReviewSubmitted();
                    }
                    dismiss();
                } else {
                    String errorMsg = response.body() != null ? response.body().getMessage() : "Failed to submit review";
                    Toast.makeText(getContext(), errorMsg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<ApiService.ReviewResponse>> call, Throwable t) {
                submitButton.setEnabled(true);
                submitButton.setText("Submit");
                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
