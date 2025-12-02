package com.ron.gamecatalog.data.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ReviewsResponse {

    @SerializedName("reviews")
    private List<Review> reviews;public List<Review> getReviews() {
        return reviews;
    }

    public void setReviews(List<Review> reviews) {
        this.reviews = reviews;
    }
}
