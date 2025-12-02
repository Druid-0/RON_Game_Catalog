package com.ron.gamecatalog;

import android.app.Application;
import com.ron.gamecatalog.data.api.RetrofitClient;

public class GameCatalogApplication extends Application {
    private static GameCatalogApplication instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;

        // Initialize Retrofit
        RetrofitClient.getInstance(this);
    }

    public static GameCatalogApplication getInstance() {
        return instance;
    }
}
