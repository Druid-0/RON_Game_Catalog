package com.ron.gamecatalog.data.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Game {
    @SerializedName("id")
    private int id;

    @SerializedName("name")
    private String name;

    @SerializedName("description")
    private String description;

    @SerializedName("genre")
    private String genre;

    @SerializedName("price")
    private double price;

    @SerializedName("is_free")
    private boolean isFree;

    @SerializedName("rating")
    private float rating;

    @SerializedName("image_url")
    private String imageUrl;

    @SerializedName("trailer_url")
    private String trailerUrl;

    @SerializedName("trailer_type")
    private String trailerType;

    @SerializedName("developer")
    private String developer;

    @SerializedName("publisher")
    private String publisher;

    @SerializedName("release_date")
    private String releaseDate;

    @SerializedName("requirements")
    private List<SystemRequirement> requirements;

    @SerializedName("reviews")
    private List<Review> reviews;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    // Constructors
    public Game() {}

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public boolean isFree() { return isFree; }
    public void setFree(boolean free) { isFree = free; }

    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getTrailerUrl() { return trailerUrl; }
    public void setTrailerUrl(String trailerUrl) { this.trailerUrl = trailerUrl; }

    public String getTrailerType() { return trailerType; }
    public void setTrailerType(String trailerType) { this.trailerType = trailerType; }

    public String getDeveloper() { return developer; }
    public void setDeveloper(String developer) { this.developer = developer; }

    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }

    public String getReleaseDate() { return releaseDate; }
    public void setReleaseDate(String releaseDate) { this.releaseDate = releaseDate; }

    public List<SystemRequirement> getRequirements() { return requirements; }
    public void setRequirements(List<SystemRequirement> requirements) { this.requirements = requirements; }

    public List<Review> getReviews() { return reviews; }
    public void setReviews(List<Review> reviews) { this.reviews = reviews; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    // Helper methods
    public SystemRequirement getMinimumRequirements() {
        if (requirements == null) return null;
        for (SystemRequirement req : requirements) {
            if ("minimum".equals(req.getRequirementType())) {
                return req;
            }
        }
        return null;
    }

    public SystemRequirement getRecommendedRequirements() {
        if (requirements == null) return null;
        for (SystemRequirement req : requirements) {
            if ("recommended".equals(req.getRequirementType())) {
                return req;
            }
        }
        return null;
    }

    public String getPriceFormatted() {
        return isFree ? "Free" : String.format("$%.2f", price);
    }
}
