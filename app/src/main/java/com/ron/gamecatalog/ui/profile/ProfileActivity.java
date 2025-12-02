package com.ron.gamecatalog.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.ron.gamecatalog.R;
import com.ron.gamecatalog.ui.auth.LoginActivity;
import com.ron.gamecatalog.utils.PreferenceManager;

/**
 * ProfileActivity - Профиль пользователя
 */
public class ProfileActivity extends AppCompatActivity {

    private ImageView userAvatar;
    private TextView username, userEmail, totalTime;
    private MaterialCardView historyCard, reviewsCard, settingsCard, adminCard;
    private MaterialButton logoutButton;

    private PreferenceManager preferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        preferenceManager = new PreferenceManager(this);

        initViews();
        loadUserProfile();
        setupListeners();
    }

    private void initViews() {
        userAvatar = findViewById(R.id.userAvatar);
        username = findViewById(R.id.username);
        userEmail = findViewById(R.id.userEmail);
        totalTime = findViewById(R.id.totalTime);
        historyCard = findViewById(R.id.historyCard);
        reviewsCard = findViewById(R.id.reviewsCard);
        settingsCard = findViewById(R.id.settingsCard);
        adminCard = findViewById(R.id.adminCard);
        logoutButton = findViewById(R.id.logoutButton);

        // Show admin card only for admins
        if (preferenceManager.isAdmin()) {
            adminCard.setVisibility(android.view.View.VISIBLE);
        } else {
            adminCard.setVisibility(android.view.View.GONE);
        }
    }

    private void loadUserProfile() {
        // Load user data from preferences
        String usernameStr = preferenceManager.getUsername();
        String emailStr = preferenceManager.getUserEmail();

        username.setText(usernameStr);
        userEmail.setText(emailStr);

        // TODO: Load stats from API
        totalTime.setText("0 hours");
    }

    private void setupListeners() {
        historyCard.setOnClickListener(v -> {
            Toast.makeText(this, "View history feature coming soon!", Toast.LENGTH_SHORT).show();
        });

        reviewsCard.setOnClickListener(v -> {
            Toast.makeText(this, "My reviews feature coming soon!", Toast.LENGTH_SHORT).show();
        });

        settingsCard.setOnClickListener(v -> {
            Toast.makeText(this, "Settings feature coming soon!", Toast.LENGTH_SHORT).show();
        });

        adminCard.setOnClickListener(v -> {
            Intent intent = new Intent(this, com.ron.gamecatalog.ui.admin.AdminActivity.class);
            startActivity(intent);
        });

        logoutButton.setOnClickListener(v -> logout());
    }

    private void logout() {
        preferenceManager.logout();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();

        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
    }
}
