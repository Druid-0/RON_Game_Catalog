package com.ron.gamecatalog.ui.details;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.ron.gamecatalog.R;
import com.ron.gamecatalog.data.model.Review;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * ReviewAdapter - Адаптер для отображения отзывов
 */
public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder> {

    private List<Review> reviews = new ArrayList<>();

    public void setReviews(List<Review> reviews) {
        this.reviews = reviews != null ? reviews : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_review, parent, false);
        return new ReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        Review review = reviews.get(position);
        holder.bind(review);
    }

    @Override
    public int getItemCount() {
        return reviews.size();
    }

    static class ReviewViewHolder extends RecyclerView.ViewHolder {
        private ImageView userAvatar;
        private TextView username, rating, reviewText, reviewDate;

        public ReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            userAvatar = itemView.findViewById(R.id.userAvatar);
            username = itemView.findViewById(R.id.username);
            rating = itemView.findViewById(R.id.rating);
            reviewText = itemView.findViewById(R.id.reviewText);
            reviewDate = itemView.findViewById(R.id.reviewDate);
        }

        public void bind(Review review) {
            // Username
            if (review.getUser() != null) {
                username.setText(review.getUser().getUsername());

                // Load avatar if available
                if (review.getUser().getAvatarUrl() != null) {
                    Glide.with(itemView.getContext())
                            .load(review.getUser().getAvatarUrl())
                            .circleCrop()
                            .into(userAvatar);
                }
            }

            // Rating
            rating.setText(String.format("%.1f", review.getRating()));

            // Review text
            reviewText.setText(review.getReviewText());

            // Date
            reviewDate.setText(formatDate(review.getCreatedAt()));
        }

        private String formatDate(String dateString) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault());
                Date date = sdf.parse(dateString);
                if (date != null) {
                    long diff = System.currentTimeMillis() - date.getTime();
                    long days = TimeUnit.MILLISECONDS.toDays(diff);

                    if (days == 0) {
                        return "Today";
                    } else if (days == 1) {
                        return "Yesterday";
                    } else if (days < 7) {
                        return days + " days ago";
                    } else if (days < 30) {
                        return (days / 7) + " weeks ago";
                    } else {
                        return (days / 30) + " months ago";
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return dateString;
        }
    }
}
