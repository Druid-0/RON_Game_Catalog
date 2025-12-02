package com.ron.gamecatalog.data.api;

import com.ron.gamecatalog.data.model.*;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    // ========== AUTH ENDPOINTS ==========

    @POST("auth/register")
    Call<ApiResponse<AuthResponse>> register(@Body RegisterRequest request);

    @POST("auth/login")
    Call<ApiResponse<AuthResponse>> login(@Body LoginRequest request);

    @POST("auth/google")
    Call<ApiResponse<AuthResponse>> googleLogin(@Body GoogleLoginRequest request);

    @GET("auth/profile")
    Call<ApiResponse<UserResponse>> getProfile();

    @PUT("auth/profile")
    Call<ApiResponse<UserResponse>> updateProfile(@Body UpdateProfileRequest request);


    // ========== GAMES ENDPOINTS ==========

    @GET("games")
    Call<ApiResponse<GamesResponse>> getGames(
        @Query("genre") String genre,
        @Query("priceMin") Double priceMin,
        @Query("priceMax") Double priceMax,
        @Query("search") String search,
        @Query("sortBy") String sortBy,
        @Query("order") String order
    );

    @GET("games/{id}")
    Call<ApiResponse<GameResponse>> getGameById(@Path("id") int gameId);

    @GET("games/{id}/requirements")
    Call<ApiResponse<RequirementsResponse>> getGameRequirements(@Path("id") int gameId);

    @POST("games")
    Call<ApiResponse<GameResponse>> createGame(@Body Game game);

    @PUT("games/{id}")
    Call<ApiResponse<GameResponse>> updateGame(@Path("id") int gameId, @Body Game game);

    @DELETE("games/{id}")
    Call<ApiResponse<Void>> deleteGame(@Path("id") int gameId);


    // ========== REVIEWS ENDPOINTS ==========

    @GET("reviews/games/{gameId}/reviews")
    Call<ApiResponse<ReviewsResponse>> getGameReviews(@Path("gameId") int gameId);

    @POST("reviews/games/{gameId}/reviews")
    Call<ApiResponse<ReviewResponse>> createReview(
        @Path("gameId") int gameId,
        @Body Review review
    );

    @PUT("reviews/{id}")
    Call<ApiResponse<ReviewResponse>> updateReview(
        @Path("id") int reviewId,
        @Body Review review
    );

    @DELETE("reviews/{id}")
    Call<ApiResponse<Void>> deleteReview(@Path("id") int reviewId);


    // ========== USER ENDPOINTS ==========

    @GET("user/history")
    Call<ApiResponse<HistoryResponse>> getUserHistory(@Query("limit") Integer limit);

    @POST("user/history")
    Call<ApiResponse<HistoryEntryResponse>> addToHistory(@Body HistoryRequest request);

    @GET("user/stats")
    Call<ApiResponse<StatsResponse>> getUserStats();

    @PUT("user/stats")
    Call<ApiResponse<StatsResponse>> updateUserStats(@Body StatsRequest request);

    @GET("user/reviews")
    Call<ApiResponse<ReviewsResponse>> getUserReviews();


    // ========== REQUEST/RESPONSE CLASSES ==========

    class RegisterRequest {
        public String email;
        public String password;
        public String username;

        public RegisterRequest(String email, String password, String username) {
            this.email = email;
            this.password = password;
            this.username = username;
        }
    }

    class LoginRequest {
        public String email;
        public String password;

        public LoginRequest(String email, String password) {
            this.email = email;
            this.password = password;
        }
    }

    class GoogleLoginRequest {
        public String idToken;

        public GoogleLoginRequest(String idToken) {
            this.idToken = idToken;
        }
    }

    class UpdateProfileRequest {
        public String username;
        public String avatar_url;

        public UpdateProfileRequest(String username, String avatarUrl) {
            this.username = username;
            this.avatar_url = avatarUrl;
        }
    }

    class HistoryRequest {
        public int game_id;
        public int duration_seconds;

        public HistoryRequest(int gameId, int durationSeconds) {
            this.game_id = gameId;
            this.duration_seconds = durationSeconds;
        }
    }

    class StatsRequest {
        public int total_time_seconds;

        public StatsRequest(int totalTimeSeconds) {
            this.total_time_seconds = totalTimeSeconds;
        }
    }

    class UserResponse {
        public User user;
    }

    class GameResponse {
        public Game game;
    }

    class ReviewResponse {
        public Review review;
    }

    class ReviewsResponse {
        public java.util.List<Review> reviews;
        public int total;
    }

    class RequirementsResponse {
        public java.util.List<SystemRequirement> requirements;
    }

    class HistoryResponse {
        public java.util.List<HistoryEntry> history;
        public int total;
    }

    class HistoryEntry {
        public int id;
        public int user_id;
        public int game_id;
        public String viewed_at;
        public int duration_seconds;
        public Game game;
    }

    class HistoryEntryResponse {
        public HistoryEntry historyEntry;
    }

    class StatsResponse {
        public UserStats stats;
    }

    class UserStats {
        public int id;
        public int user_id;
        public int total_time_seconds;
        public String last_active_at;
        public String created_at;
    }
}
