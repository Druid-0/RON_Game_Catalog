package com.ron.gamecatalog.ui.admin;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.ron.gamecatalog.R;
import com.ron.gamecatalog.data.api.ApiService;
import com.ron.gamecatalog.data.api.RetrofitClient;
import com.ron.gamecatalog.data.model.ApiResponse;
import com.ron.gamecatalog.data.model.CreateGameRequest;
import com.ron.gamecatalog.data.model.Game;
import com.ron.gamecatalog.utils.PreferenceManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * AdminActivity - Панель администратора для добавления игр
 */
public class AdminActivity extends AppCompatActivity {

    private TextInputEditText gameNameInput, descriptionInput, genreInput, priceInput;
    private TextInputEditText imageUrlInput, trailerUrlInput, developerInput, publisherInput, releaseDateInput;
    private MaterialCheckBox isFreeCheckbox;
    private MaterialButton submitButton;
    private ProgressBar progressBar;

    private ApiService apiService;
    private PreferenceManager preferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        preferenceManager = new PreferenceManager(this);

        // Проверка прав администратора
        if (!preferenceManager.isAdmin()) {
            Toast.makeText(this, "Access denied. Admins only.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setContentView(R.layout.activity_admin);

        initViews();
        setupListeners();

        apiService = RetrofitClient.getInstance(this).getApiService();
    }

    private void initViews() {
        gameNameInput = findViewById(R.id.gameNameInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        genreInput = findViewById(R.id.genreInput);
        priceInput = findViewById(R.id.priceInput);
        imageUrlInput = findViewById(R.id.imageUrlInput);
        trailerUrlInput = findViewById(R.id.trailerUrlInput);
        developerInput = findViewById(R.id.developerInput);
        publisherInput = findViewById(R.id.publisherInput);
        releaseDateInput = findViewById(R.id.releaseDateInput);
        isFreeCheckbox = findViewById(R.id.isFreeCheckbox);
        submitButton = findViewById(R.id.submitButton);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupListeners() {
        // Когда чекбокс "Free" активирован, очищаем поле цены
        isFreeCheckbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                priceInput.setText("0");
                priceInput.setEnabled(false);
            } else {
                priceInput.setEnabled(true);
            }
        });

        submitButton.setOnClickListener(v -> submitGame());
    }

    private void submitGame() {
        String name = gameNameInput.getText().toString().trim();
        String description = descriptionInput.getText().toString().trim();
        String genre = genreInput.getText().toString().trim();
        String priceStr = priceInput.getText().toString().trim();
        String imageUrl = imageUrlInput.getText().toString().trim();
        String trailerUrl = trailerUrlInput.getText().toString().trim();
        String developer = developerInput.getText().toString().trim();
        String publisher = publisherInput.getText().toString().trim();
        String releaseDate = releaseDateInput.getText().toString().trim();
        boolean isFree = isFreeCheckbox.isChecked();

        // Validation
        if (TextUtils.isEmpty(name)) {
            gameNameInput.setError("Game name is required");
            gameNameInput.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(description)) {
            descriptionInput.setError("Description is required");
            descriptionInput.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(genre)) {
            genreInput.setError("Genre is required");
            genreInput.requestFocus();
            return;
        }

        double price = 0;
        if (!isFree) {
            try {
                price = Double.parseDouble(priceStr);
            } catch (NumberFormatException e) {
                priceInput.setError("Invalid price");
                priceInput.requestFocus();
                return;
            }
        }

        showLoading(true);

        // Create Game object
        Game game = new Game();
        game.setName(name);
        game.setDescription(description);
        game.setGenre(genre);
        game.setPrice(price);
        game.setFree(isFree);
        game.setImageUrl(imageUrl);
        game.setTrailerUrl(trailerUrl);
        game.setTrailerType(trailerUrl.contains("youtube") ? "youtube" : "direct");
        game.setDeveloper(developer);
        game.setPublisher(publisher);
        game.setReleaseDate(releaseDate);

        // Submit to API
        apiService.createGame(game).enqueue(new Callback<ApiResponse<ApiService.GameResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<ApiService.GameResponse>> call, Response<ApiResponse<ApiService.GameResponse>> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(AdminActivity.this, "Game added successfully!", Toast.LENGTH_SHORT).show();
                    clearForm();
                } else {
                    String errorMsg = response.body() != null ? response.body().getMessage() : "Failed to add game";
                    Toast.makeText(AdminActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<ApiService.GameResponse>> call, Throwable t) {
                showLoading(false);
                Toast.makeText(AdminActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void clearForm() {
        gameNameInput.setText("");
        descriptionInput.setText("");
        genreInput.setText("");
        priceInput.setText("");
        imageUrlInput.setText("");
        trailerUrlInput.setText("");
        developerInput.setText("");
        publisherInput.setText("");
        releaseDateInput.setText("");
        isFreeCheckbox.setChecked(false);
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        submitButton.setEnabled(!show);
    }
}
