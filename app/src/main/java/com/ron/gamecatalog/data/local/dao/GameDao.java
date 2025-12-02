package com.ron.gamecatalog.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.ron.gamecatalog.data.local.entity.GameEntity;
import java.util.List;

/**
 * GameDao - Data Access Object для игр
 */
@Dao
public interface GameDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(GameEntity game);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<GameEntity> games);

    @Update
    void update(GameEntity game);

    @Delete
    void delete(GameEntity game);

    @Query("SELECT * FROM games")
    List<GameEntity> getAllGames();

    @Query("SELECT * FROM games WHERE id = :gameId")
    GameEntity getGameById(int gameId);

    @Query("SELECT * FROM games WHERE genre = :genre")
    List<GameEntity> getGamesByGenre(String genre);

    @Query("SELECT * FROM games WHERE name LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%'")
    List<GameEntity> searchGames(String query);

    @Query("SELECT * FROM games WHERE isFree = 1")
    List<GameEntity> getFreeGames();

    @Query("SELECT * FROM games ORDER BY rating DESC")
    List<GameEntity> getTopRatedGames();

    @Query("DELETE FROM games")
    void deleteAll();

    @Query("DELETE FROM games WHERE cachedAt < :timestamp")
    void deleteOldCache(long timestamp);

    @Query("SELECT COUNT(*) FROM games")
    int getGamesCount();
}
