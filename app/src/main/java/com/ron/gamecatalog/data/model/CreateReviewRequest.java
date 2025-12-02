package com.ron.gamecatalog.data.model;

public class CreateReviewRequest {
    private float rating;
    private String review_text;

    public CreateReviewRequest(float rating, String reviewText) {
        this.rating = rating;
        this.review_text = reviewText;
    }

    public float getRating() {
        return rating;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    public String getReview_text() {
        return review_text;
    }

    public void setReview_text(String review_text) {
        this.review_text = review_text;
    }
}
