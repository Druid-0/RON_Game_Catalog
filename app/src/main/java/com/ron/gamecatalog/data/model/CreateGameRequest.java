package com.ron.gamecatalog.data.model;

public class CreateGameRequest {
    private String name;
    private String description;
    private String genre;
    private double price;
    private boolean is_free;
    private String image_url;
    private String trailer_url;
    private String trailer_type;
    private String developer;
    private String publisher;
    private String release_date;

    // Getters and Setters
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
        return is_free;
    }

    public void setFree(boolean free) {
        is_free = free;
    }

    public String getImageUrl() {
        return image_url;
    }

    public void setImageUrl(String image_url) {
        this.image_url = image_url;
    }

    public String getTrailerUrl() {
        return trailer_url;
    }

    public void setTrailerUrl(String trailer_url) {
        this.trailer_url = trailer_url;
    }

    public String getTrailerType() {
        return trailer_type;
    }

    public void setTrailerType(String trailer_type) {
        this.trailer_type = trailer_type;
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

    public String getRelease_date() {
        return release_date;
    }

    public void setReleaseDate(String release_date) {
        this.release_date = release_date;
    }
}
