package com.ron.gamecatalog.data.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class GamesResponse {
    @SerializedName("games")
    private List<Game> games;

    @SerializedName("total")
    private int total;

    public GamesResponse() {}

    // Getters and Setters
    public List<Game> getGames() { return games; }
    public void setGames(List<Game> games) { this.games = games; }

    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }
}
