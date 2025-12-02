package com.ron.gamecatalog.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.ron.gamecatalog.data.model.User;

public class PreferenceManager {
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;

    public PreferenceManager(Context context) {
        sharedPreferences = context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    // JWT Token
    public void saveToken(String token) {
        editor.putString(Constants.KEY_JWT_TOKEN, token);
        editor.putBoolean(Constants.KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    public String getToken() {
        return sharedPreferences.getString(Constants.KEY_JWT_TOKEN, null);
    }

    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(Constants.KEY_IS_LOGGED_IN, false);
    }

    // User data
    public void saveUser(User user) {
        editor.putInt(Constants.KEY_USER_ID, user.getId());
        editor.putString(Constants.KEY_USERNAME, user.getUsername());
        editor.putString(Constants.KEY_USER_EMAIL, user.getEmail());
        editor.putBoolean(Constants.KEY_IS_ADMIN, user.isAdmin());
        editor.apply();
    }

    public int getUserId() {
        return sharedPreferences.getInt(Constants.KEY_USER_ID, -1);
    }

    public String getUsername() {
        return sharedPreferences.getString(Constants.KEY_USERNAME, "");
    }

    public String getUserEmail() {
        return sharedPreferences.getString(Constants.KEY_USER_EMAIL, "");
    }

    public boolean isAdmin() {
        return sharedPreferences.getBoolean(Constants.KEY_IS_ADMIN, false);
    }

    // Logout
    public void logout() {
        editor.clear();
        editor.apply();
    }
}
