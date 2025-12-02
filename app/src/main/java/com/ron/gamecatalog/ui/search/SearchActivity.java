package com.ron.gamecatalog.ui.search;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.chip.ChipGroup;
import com.ron.gamecatalog.R;
import com.ron.gamecatalog.data.api.ApiService;
import com.ron.gamecatalog.data.api.RetrofitClient;
import com.ron.gamecatalog.data.model.ApiResponse;
import com.ron.gamecatalog.data.model.Game;
import com.ron.gamecatalog.data.model.GamesResponse;
import com.ron.gamecatalog.ui.details.GameDetailsActivity;
import com.ron.gamecatalog.utils.Constants;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * SearchActivity - Поиск игр
 */
public class SearchActivity extends AppCompatActivity {

    private EditText searchInput;
    private ImageView backButton;
    private RecyclerView searchResultsRecyclerView;
    private LinearLayout emptyState;
    private ProgressBar progressBar;
    private ChipGroup filterChipGroup;

    private SearchResultAdapter searchAdapter;
    private ApiService apiService;

    private String currentQuery = "";
    private boolean showFreeOnly = false;
    private boolean showTopRated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        initViews();
        setupRecyclerView();
        setupListeners();

        apiService = RetrofitClient.getInstance(this).getApiService();

        // Load all games initially
        searchGames("");
    }

    private void initViews() {
        searchInput = findViewById(R.id.searchInput);
        backButton = findViewById(R.id.backButton);
        searchResultsRecyclerView = findViewById(R.id.searchResultsRecyclerView);
        emptyState = findViewById(R.id.emptyState);
        progressBar = findViewById(R.id.progressBar);
        filterChipGroup = findViewById(R.id.filterChipGroup);
    }

    private void setupRecyclerView() {
        searchAdapter = new SearchResultAdapter();
        searchResultsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        searchResultsRecyclerView.setAdapter(searchAdapter);

        searchAdapter.setOnGameClickListener(this::openGameDetails);
    }

    private void setupListeners() {
        backButton.setOnClickListener(v -> onBackPressed());

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery = s.toString();
                searchGames(currentQuery);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        filterChipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                int selectedChipId = checkedIds.get(0);

                showFreeOnly = (selectedChipId == R.id.chipFreeOnly);
                showTopRated = (selectedChipId == R.id.chipHighRated);

                searchGames(currentQuery);
            }
        });
    }

    private void searchGames(String query) {
        showLoading(true);

        Double priceMin = null;
        Double priceMax = showFreeOnly ? 0.0 : null;
        String sortBy = showTopRated ? "rating" : null;
        String order = showTopRated ? "DESC" : null;

        apiService.getGames(null, priceMin, priceMax, query.isEmpty() ? null : query, sortBy, order)
                .enqueue(new Callback<ApiResponse<GamesResponse>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<GamesResponse>> call, Response<ApiResponse<GamesResponse>> response) {
                        showLoading(false);
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            GamesResponse gamesResponse = response.body().getData();
                            List<Game> games = gamesResponse.getGames();
                            displayResults(games);
                        } else {
                            displayResults(null);
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<GamesResponse>> call, Throwable t) {
                        showLoading(false);
                        Toast.makeText(SearchActivity.this, "Поиск недоступен в офлайн режиме", Toast.LENGTH_SHORT).show();
                        displayResults(null);
                    }
                });
    }

    private void displayResults(List<Game> games) {
        if (games == null || games.isEmpty()) {
            searchResultsRecyclerView.setVisibility(View.GONE);
            emptyState.setVisibility(View.VISIBLE);
        } else {
            searchResultsRecyclerView.setVisibility(View.VISIBLE);
            emptyState.setVisibility(View.GONE);
            searchAdapter.setGames(games);
        }
    }

    private void openGameDetails(Game game) {
        Intent intent = new Intent(this, GameDetailsActivity.class);
        intent.putExtra(Constants.EXTRA_GAME_ID, game.getId());
        startActivity(intent);
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }
}
