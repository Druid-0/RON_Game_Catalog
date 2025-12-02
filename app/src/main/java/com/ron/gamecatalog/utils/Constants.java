package com.ron.gamecatalog.utils;

public class Constants {
    // SharedPreferences
    public static final String PREF_NAME = "RON_PREFS";
    public static final String KEY_JWT_TOKEN = "jwt_token";
    public static final String KEY_USER_ID = "user_id";
    public static final String KEY_USERNAME = "username";
    public static final String KEY_USER_EMAIL = "user_email";
    public static final String KEY_IS_ADMIN = "is_admin";
    public static final String KEY_IS_LOGGED_IN = "is_logged_in";

    // Intent extras
    public static final String EXTRA_GAME_ID = "game_id";
    public static final String EXTRA_GAME = "game";

    // Request codes
    public static final int RC_GOOGLE_SIGN_IN = 9001;

    // Video player
    public static final String VIDEO_TYPE_YOUTUBE = "youtube";
    public static final String VIDEO_TYPE_DIRECT = "direct";

    // Compatibility check results
    public static final String COMPAT_RUNNABLE = "runnable";
    public static final String COMPAT_MAYBE = "maybe";
    public static final String COMPAT_NOT_RUNNABLE = "not_runnable";

    // Genres
    public static final String[] GENRES = {
        "FPS",
        "MOBA",
        "Battle Royale",
        "Survival",
        "Action",
        "RPG",
        "Strategy",
        "Sports",
        "Horror",
        "Casual"
    };

    // Sort options
    public static final String SORT_BY_RATING = "rating";
    public static final String SORT_BY_NAME = "name";
    public static final String SORT_BY_PRICE = "price";
    public static final String SORT_BY_RELEASE_DATE = "release_date";

    public static final String ORDER_ASC = "ASC";
    public static final String ORDER_DESC = "DESC";
}
