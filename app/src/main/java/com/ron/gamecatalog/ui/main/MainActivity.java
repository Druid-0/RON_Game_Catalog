package com.ron.gamecatalog.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.ron.gamecatalog.R;
import com.ron.gamecatalog.data.api.ApiService;
import com.ron.gamecatalog.data.api.RetrofitClient;
import com.ron.gamecatalog.data.model.ApiResponse;
import com.ron.gamecatalog.data.model.Game;
import com.ron.gamecatalog.data.model.GamesResponse;
import com.ron.gamecatalog.ui.auth.LoginActivity;
import com.ron.gamecatalog.ui.details.GameDetailsActivity;
import com.ron.gamecatalog.ui.profile.ProfileActivity;
import com.ron.gamecatalog.ui.search.SearchActivity;
import com.ron.gamecatalog.utils.Constants;
import com.ron.gamecatalog.utils.PreferenceManager;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * MainActivity - Главный экран с 3D каруселью игр
 */
public class MainActivity extends AppCompatActivity {

    private ViewPager2 gamesCarousel;
    private GameCarouselAdapter carouselAdapter;
    private ChipGroup genreChipGroup;
    private ProgressBar progressBar;
    private ImageView searchIcon, profileIcon;

    private ApiService apiService;
    private PreferenceManager preferenceManager;

    private String selectedGenre = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupCarousel();
        setupListeners();

        preferenceManager = new PreferenceManager(this);
        apiService = RetrofitClient.getInstance(this).getApiService();

        loadGames(null);
    }

    private void initViews() {
        gamesCarousel = findViewById(R.id.gamesCarousel);
        genreChipGroup = findViewById(R.id.genreChipGroup);
        progressBar = findViewById(R.id.progressBar);
        searchIcon = findViewById(R.id.searchIcon);
        profileIcon = findViewById(R.id.profileIcon);
    }

    private void setupCarousel() {
        carouselAdapter = new GameCarouselAdapter();
        gamesCarousel.setAdapter(carouselAdapter);

        // Setup 3D transformation
        gamesCarousel.setPageTransformer(new CarouselPageTransformer());

        // Optimize for offscreen pages
        gamesCarousel.setOffscreenPageLimit(3);

        // Click listener
        carouselAdapter.setOnGameClickListener(this::openGameDetails);
    }

    private void setupListeners() {
        // Genre filter
        genreChipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                int selectedChipId = checkedIds.get(0);
                Chip selectedChip = findViewById(selectedChipId);
                if (selectedChip != null) {
                    String genre = selectedChip.getText().toString();
                    selectedGenre = genre.equals("All") ? null : genre;
                    loadGames(selectedGenre);
                }
            }
        });

        // Search icon
        searchIcon.setOnClickListener(v -> {
            Intent intent = new Intent(this, SearchActivity.class);
            startActivity(intent);
        });

        // Profile icon
        profileIcon.setOnClickListener(v -> {
            if (preferenceManager.isLoggedIn()) {
                Intent intent = new Intent(this, ProfileActivity.class);
                startActivity(intent);
            } else {
                // Предложить войти
                Intent intent = new Intent(this, LoginActivity.class);
                startActivity(intent);
            }
        });
    }

    private void loadGames(String genre) {
        showLoading(true);

        apiService.getGames(genre, null, null, null, null, null).enqueue(new Callback<ApiResponse<GamesResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<GamesResponse>> call, Response<ApiResponse<GamesResponse>> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    GamesResponse gamesResponse = response.body().getData();
                    List<Game> games = gamesResponse.getGames();
                    carouselAdapter.setGames(games);

                    if (games.isEmpty()) {
                        Toast.makeText(MainActivity.this, "No games found", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(MainActivity.this, "Failed to load games", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<GamesResponse>> call, Throwable t) {
                showLoading(false);
                // Показать демо игры если нет подключения
                Toast.makeText(MainActivity.this, "Работаем в офлайн режиме", Toast.LENGTH_SHORT).show();
                loadDemoGames();
            }
        });
    }

    private void loadDemoGames() {
        // Создаем демо игры для офлайн режима
        List<Game> demoGames = new ArrayList<>();

        Game game1 = new Game();
        game1.setId(1);
        game1.setName("Counter-Strike 2");
        game1.setGenre("FPS");
        game1.setDescription("Легендарный многопользовательский шутер от Valve");
        game1.setFree(true);
        game1.setRating(4.5f);
        game1.setImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/730/header.jpg");
        demoGames.add(game1);

        Game game2 = new Game();
        game2.setId(2);
        game2.setName("Dota 2");
        game2.setGenre("MOBA");
        game2.setDescription("Популярная многопользовательская онлайн-арена");
        game2.setFree(true);
        game2.setRating(4.3f);
        game2.setImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/570/header.jpg");
        demoGames.add(game2);

        Game game3 = new Game();
        game3.setId(3);
        game3.setName("Apex Legends");
        game3.setGenre("Battle Royale");
        game3.setDescription("Динамичная королевская битва с уникальными персонажами");
        game3.setFree(true);
        game3.setRating(4.4f);
        game3.setImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/1172470/header.jpg");
        demoGames.add(game3);

        carouselAdapter.setGames(demoGames);
    }

    private void openGameDetails(Game game) {
        Intent intent = new Intent(this, GameDetailsActivity.class);
        intent.putExtra(Constants.EXTRA_GAME_ID, game.getId());
        startActivity(intent);
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        gamesCarousel.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload games when returning to this screen
        if (selectedGenre != null || carouselAdapter.getItemCount() == 0) {
            loadGames(selectedGenre);
        }
    }
}
