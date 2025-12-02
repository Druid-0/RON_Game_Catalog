package com.ron.gamecatalog.data.local;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.ron.gamecatalog.data.local.dao.GameDao;
import com.ron.gamecatalog.data.local.entity.GameEntity;

/**
 * AppDatabase - Room Database
 */
@Database(entities = {GameEntity.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;

    public abstract GameDao gameDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                    context.getApplicationContext(),
                    AppDatabase.class,
                    "ron_games_db"
            )
            .fallbackToDestructiveMigration()
            .build();
        }
        return instance;
    }

    /**
     * Очистить устаревший кеш (старше 24 часов)
     */
    public void clearOldCache() {
        new Thread(() -> {
            long oneDayAgo = System.currentTimeMillis() - (24 * 60 * 60 * 1000);
            gameDao().deleteOldCache(oneDayAgo);
        }).start();
    }
}
