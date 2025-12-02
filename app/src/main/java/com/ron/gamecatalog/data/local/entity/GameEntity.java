package com.ron.gamecatalog.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;
import com.ron.gamecatalog.data.local.converter.SystemRequirementsConverter;
import com.ron.gamecatalog.data.model.SystemRequirement;
import java.util.List;

/**
 * GameEntity - Entity для Room Database
 */
@Entity(tableName = "games")
@TypeConverters(SystemRequirementsConverter.class)
public class GameEntity {
    @PrimaryKey
    private int id;
    private String name;
    private String description;
    private String genre;
    private double price;
    private boolean isFree;
    private float rating;
    private String imageUrl;
    private String trailerUrl;
    private String trailerType;
    private String developer;
    private String publisher;
    private String releaseDate;
    private List<SystemRequirement> requirements;
    private long cachedAt; // Timestamp когда был кеширован

    // Constructors
    public GameEntity() {
        this.cachedAt = System.currentTimeMillis();
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public boolean isFree() {
        return isFree;
    }

    public void setFree(boolean free) {
        isFree = free;
    }

    public float getRating() {
        return rating;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getTrailerUrl() {
        return trailerUrl;
    }

    public void setTrailerUrl(String trailerUrl) {
        this.trailerUrl = trailerUrl;
    }

    public String getTrailerType() {
        return trailerType;
    }

    public void setTrailerType(String trailerType) {
        this.trailerType = trailerType;
    }

    public String getDeveloper() {
        return developer;
    }

    public void setDeveloper(String developer) {
        this.developer = developer;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public String getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(String releaseDate) {
        this.releaseDate = releaseDate;
    }

    public List<SystemRequirement> getRequirements() {
        return requirements;
    }

    public void setRequirements(List<SystemRequirement> requirements) {
        this.requirements = requirements;
    }

    public long getCachedAt() {
        return cachedAt;
    }

    public void setCachedAt(long cachedAt) {
        this.cachedAt = cachedAt;
    }
}
