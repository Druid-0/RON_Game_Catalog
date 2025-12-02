package com.ron.gamecatalog.ui.details;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Window;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import com.google.android.material.button.MaterialButton;
import com.ron.gamecatalog.R;
import com.ron.gamecatalog.utils.CompatibilityChecker;

/**
 * CompatibilityDialog - Диалог с результатами проверки совместимости
 */
public class CompatibilityDialog extends Dialog {

    private CompatibilityChecker.CompatibilityResult result;

    private TextView statusText, overallScore, messageText;
    private TextView cpuScore, gpuScore, ramScore, storageScore;
    private ProgressBar cpuProgressBar, gpuProgressBar, ramProgressBar, storageProgressBar;
    private TextView deviceSpecs;
    private MaterialButton closeButton;

    public CompatibilityDialog(@NonNull Context context, CompatibilityChecker.CompatibilityResult result) {
        super(context);
        this.result = result;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_compatibility_result);

        initViews();
        displayResults();
        setupListeners();
    }

    private void initViews() {
        statusText = findViewById(R.id.statusText);
        overallScore = findViewById(R.id.overallScore);
        messageText = findViewById(R.id.messageText);

        cpuScore = findViewById(R.id.cpuScore);
        gpuScore = findViewById(R.id.gpuScore);
        ramScore = findViewById(R.id.ramScore);
        storageScore = findViewById(R.id.storageScore);

        cpuProgressBar = findViewById(R.id.cpuProgressBar);
        gpuProgressBar = findViewById(R.id.gpuProgressBar);
        ramProgressBar = findViewById(R.id.ramProgressBar);
        storageProgressBar = findViewById(R.id.storageProgressBar);

        deviceSpecs = findViewById(R.id.deviceSpecs);
        closeButton = findViewById(R.id.closeButton);
    }

    private void displayResults() {
        // Status
        statusText.setText(result.getStatusText());
        statusText.setTextColor(Color.parseColor(result.getStatusColor()));

        // Overall Score
        overallScore.setText(String.format("Overall Score: %d/100", result.overallScore));

        // Message
        messageText.setText(result.message);

        // CPU Score
        cpuScore.setText(String.format("%d/100", result.cpuScore));
        cpuProgressBar.setProgress(result.cpuScore);
        setProgressBarColor(cpuProgressBar, result.cpuScore);

        // GPU Score
        gpuScore.setText(String.format("%d/100", result.gpuScore));
        gpuProgressBar.setProgress(result.gpuScore);
        setProgressBarColor(gpuProgressBar, result.gpuScore);

        // RAM Score
        ramScore.setText(String.format("%d/100", result.ramScore));
        ramProgressBar.setProgress(result.ramScore);
        setProgressBarColor(ramProgressBar, result.ramScore);

        // Storage Score
        storageScore.setText(String.format("%d/100", result.storageScore));
        storageProgressBar.setProgress(result.storageScore);
        setProgressBarColor(storageProgressBar, result.storageScore);

        // Device Specs
        if (result.deviceSpecs != null) {
            deviceSpecs.setText(result.deviceSpecs.toString());
        }
    }

    private void setProgressBarColor(ProgressBar progressBar, int score) {
        int color;
        if (score >= 80) {
            color = Color.parseColor("#10B981"); // Green
        } else if (score >= 50) {
            color = Color.parseColor("#F59E0B"); // Orange
        } else {
            color = Color.parseColor("#EF4444"); // Red
        }
        progressBar.getProgressDrawable().setColorFilter(color, android.graphics.PorterDuff.Mode.SRC_IN);
    }

    private void setupListeners() {
        closeButton.setOnClickListener(v -> dismiss());
    }
}
