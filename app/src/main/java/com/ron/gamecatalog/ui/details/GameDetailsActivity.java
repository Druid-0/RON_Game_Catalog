package com.ron.gamecatalog.ui.details;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.ui.PlayerView;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.button.MaterialButton;
import com.ron.gamecatalog.R;
import com.ron.gamecatalog.data.api.ApiService;
import com.ron.gamecatalog.data.api.RetrofitClient;
import com.ron.gamecatalog.data.model.ApiResponse;
import com.ron.gamecatalog.data.model.Game;
import com.ron.gamecatalog.data.model.Review;
import com.ron.gamecatalog.data.model.SystemRequirement;
import com.ron.gamecatalog.utils.Constants;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * GameDetailsActivity - Экран с деталями игры
 */
public class GameDetailsActivity extends AppCompatActivity {

    private CollapsingToolbarLayout collapsingToolbar;
    private ImageView gameHeaderImage;
    private TextView gameTitle, gameGenre, gameRating, gamePrice, gameDescription;
    private TextView minRequirements, recommendedRequirements;
    private PlayerView videoPlayer;
    private MaterialButton checkCompatibilityButton, writeReviewButton;
    private RecyclerView reviewsRecyclerView;
    private ProgressBar progressBar;

    private ExoPlayer player;
    private ApiService apiService;
    private ReviewAdapter reviewAdapter;

    private int gameId;
    private Game currentGame;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_details);

        gameId = getIntent().getIntExtra(Constants.EXTRA_GAME_ID, -1);
        if (gameId == -1) {
            Toast.makeText(this, "Invalid game ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupToolbar();
        setupRecyclerView();
        setupListeners();

        apiService = RetrofitClient.getInstance(this).getApiService();

        loadGameDetails();
        loadReviews();
    }

    private void initViews() {
        collapsingToolbar = findViewById(R.id.collapsingToolbar);
        gameHeaderImage = findViewById(R.id.gameHeaderImage);
        gameTitle = findViewById(R.id.gameTitle);
        gameGenre = findViewById(R.id.gameGenre);
        gameRating = findViewById(R.id.gameRating);
        gamePrice = findViewById(R.id.gamePrice);
        gameDescription = findViewById(R.id.gameDescription);
        minRequirements = findViewById(R.id.minRequirements);
        recommendedRequirements = findViewById(R.id.recommendedRequirements);
        videoPlayer = findViewById(R.id.videoPlayer);
        checkCompatibilityButton = findViewById(R.id.checkCompatibilityButton);
        writeReviewButton = findViewById(R.id.writeReviewButton);
        reviewsRecyclerView = findViewById(R.id.reviewsRecyclerView);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupRecyclerView() {
        reviewAdapter = new ReviewAdapter();
        reviewsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        reviewsRecyclerView.setAdapter(reviewAdapter);
    }

    private void setupListeners() {
        checkCompatibilityButton.setOnClickListener(v -> checkCompatibility());
        writeReviewButton.setOnClickListener(v -> openReviewDialog());
    }

    private void loadGameDetails() {
        showLoading(true);

        apiService.getGameById(gameId).enqueue(new Callback<ApiResponse<ApiService.GameResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<ApiService.GameResponse>> call, Response<ApiResponse<ApiService.GameResponse>> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    currentGame = response.body().getData().game;
                    displayGameDetails(currentGame);
                } else {
                    Toast.makeText(GameDetailsActivity.this, "Failed to load game details", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<ApiService.GameResponse>> call, Throwable t) {
                showLoading(false);
                Toast.makeText(GameDetailsActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayGameDetails(Game game) {
        // Set title
        gameTitle.setText(game.getName());
        collapsingToolbar.setTitle(game.getName());

        // Set genre
        gameGenre.setText(game.getGenre());

        // Set rating
        gameRating.setText(String.format("%.1f", game.getRating()));

        // Set price
        if (game.isFree()) {
            gamePrice.setText(R.string.free);
        } else {
            gamePrice.setText(String.format("$%.2f", game.getPrice()));
        }

        // Set description
        gameDescription.setText(game.getDescription());

        // Load header image
        Glide.with(this)
                .load(game.getImageUrl())
                .centerCrop()
                .into(gameHeaderImage);

        // Setup video player
        if (game.getTrailerUrl() != null && !game.getTrailerUrl().isEmpty()) {
            setupVideoPlayer(game.getTrailerUrl(), game.getTrailerType());
        }

        // Display requirements
        displayRequirements(game.getRequirements());
    }

    private void setupVideoPlayer(String url, String type) {
        player = new ExoPlayer.Builder(this).build();
        videoPlayer.setPlayer(player);

        String videoUrl = url;

        // Convert YouTube URL if needed
        if ("youtube".equalsIgnoreCase(type)) {
            // For YouTube, we'll need to extract video ID and use a different approach
            // For now, we'll try to load directly
            videoUrl = convertYouTubeUrl(url);
        }

        MediaItem mediaItem = MediaItem.fromUri(videoUrl);
        player.setMediaItem(mediaItem);
        player.prepare();
    }

    private String convertYouTubeUrl(String youtubeUrl) {
        // Extract video ID from YouTube URL
        // e.g., https://www.youtube.com/watch?v=edYCtaNueQY -> edYCtaNueQY
        String videoId = youtubeUrl.substring(youtubeUrl.lastIndexOf("=") + 1);

        // Note: Direct YouTube playback is restricted.
        // In production, you'd use YouTube Android Player API or embed player
        // For now, we'll return the original URL
        return youtubeUrl;
    }

    private void displayRequirements(List<SystemRequirement> requirements) {
        if (requirements == null || requirements.isEmpty()) {
            minRequirements.setText("No requirements available");
            recommendedRequirements.setText("No requirements available");
            return;
        }

        for (SystemRequirement req : requirements) {
            String reqText = formatRequirements(req);

            if ("minimum".equalsIgnoreCase(req.getRequirementType())) {
                minRequirements.setText(reqText);
            } else if ("recommended".equalsIgnoreCase(req.getRequirementType())) {
                recommendedRequirements.setText(reqText);
            }
        }
    }

    private String formatRequirements(SystemRequirement req) {
        return "OS: " + req.getOs() + "\n" +
                "CPU: " + req.getCpu() + "\n" +
                "GPU: " + req.getGpu() + "\n" +
                "RAM: " + req.getRamGb() + " GB\n" +
                "Storage: " + req.getStorageGb() + " GB\n" +
                "DirectX: " + req.getDirectx();
    }

    private void loadReviews() {
        apiService.getGameReviews(gameId).enqueue(new Callback<ApiResponse<ApiService.ReviewsResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<ApiService.ReviewsResponse>> call, Response<ApiResponse<ApiService.ReviewsResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    ApiService.ReviewsResponse reviewsResponse = response.body().getData();
                    reviewAdapter.setReviews(reviewsResponse.reviews);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<ApiService.ReviewsResponse>> call, Throwable t) {
                // Silent failure for reviews
            }
        });
    }

    private void checkCompatibility() {
        if (currentGame == null || currentGame.getRequirements() == null || currentGame.getRequirements().isEmpty()) {
            Toast.makeText(this, "No requirements information available", Toast.LENGTH_SHORT).show();
            return;
        }

        // Импортируем CompatibilityChecker
        com.ron.gamecatalog.utils.CompatibilityChecker.CompatibilityResult result =
                com.ron.gamecatalog.utils.CompatibilityChecker.checkCompatibility(this, currentGame.getRequirements());

        // Показываем диалог с результатами
        CompatibilityDialog dialog = new CompatibilityDialog(this, result);
        dialog.show();
    }

    private void openReviewDialog() {
        WriteReviewDialog dialog = new WriteReviewDialog(this, gameId, () -> {
            // Reload reviews after submission
            loadReviews();
        });
        dialog.show();
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (player != null) {
            player.pause();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (player != null) {
            player.release();
            player = null;
        }
    }
}
