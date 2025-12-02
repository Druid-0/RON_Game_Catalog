package com.ron.gamecatalog.ui.main;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.google.android.material.button.MaterialButton;
import com.ron.gamecatalog.R;
import com.ron.gamecatalog.data.model.Game;
import java.util.ArrayList;
import java.util.List;

/**
 * GameCarouselAdapter - Адаптер для 3D карусели игр
 */
public class GameCarouselAdapter extends RecyclerView.Adapter<GameCarouselAdapter.GameViewHolder> {

    private List<Game> games = new ArrayList<>();
    private OnGameClickListener listener;

    public interface OnGameClickListener {
        void onGameClick(Game game);
    }

    public void setOnGameClickListener(OnGameClickListener listener) {
        this.listener = listener;
    }

    public void setGames(List<Game> games) {
        this.games = games != null ? games : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_game_carousel, parent, false);
        return new GameViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GameViewHolder holder, int position) {
        Game game = games.get(position);
        holder.bind(game);
    }

    @Override
    public int getItemCount() {
        return games.size();
    }

    class GameViewHolder extends RecyclerView.ViewHolder {
        private ImageView gameImage;
        private TextView gameName, gameGenre, gameRating, gamePrice, gameDescription;
        private MaterialButton viewDetailsButton;

        public GameViewHolder(@NonNull View itemView) {
            super(itemView);
            gameImage = itemView.findViewById(R.id.gameImage);
            gameName = itemView.findViewById(R.id.gameName);
            gameGenre = itemView.findViewById(R.id.gameGenre);
            gameRating = itemView.findViewById(R.id.gameRating);
            gamePrice = itemView.findViewById(R.id.gamePrice);
            gameDescription = itemView.findViewById(R.id.gameDescription);
            viewDetailsButton = itemView.findViewById(R.id.viewDetailsButton);
        }

        public void bind(Game game) {
            gameName.setText(game.getName());
            gameGenre.setText(game.getGenre());
            gameRating.setText(String.format("%.1f", game.getRating()));
            gameDescription.setText(game.getDescription());

            // Price
            if (game.isFree()) {
                gamePrice.setText(R.string.free);
            } else {
                gamePrice.setText(String.format("$%.2f", game.getPrice()));
            }

            // Load image with Glide
            Glide.with(itemView.getContext())
                    .load(game.getImageUrl())
                    .centerCrop()
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .placeholder(R.drawable.ic_launcher_foreground)
                    .error(R.drawable.ic_launcher_foreground)
                    .into(gameImage);

            // Click listeners
            viewDetailsButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onGameClick(game);
                }
            });

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onGameClick(game);
                }
            });
        }
    }
}
