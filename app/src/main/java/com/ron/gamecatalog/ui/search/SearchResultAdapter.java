package com.ron.gamecatalog.ui.search;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.ron.gamecatalog.R;
import com.ron.gamecatalog.data.model.Game;
import java.util.ArrayList;
import java.util.List;

/**
 * SearchResultAdapter - Адаптер для результатов поиска
 */
public class SearchResultAdapter extends RecyclerView.Adapter<SearchResultAdapter.SearchResultViewHolder> {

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
    public SearchResultViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_search_result, parent, false);
        return new SearchResultViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SearchResultViewHolder holder, int position) {
        Game game = games.get(position);
        holder.bind(game);
    }

    @Override
    public int getItemCount() {
        return games.size();
    }

    class SearchResultViewHolder extends RecyclerView.ViewHolder {
        private ImageView gameImage;
        private TextView gameName, gameGenre, gameRating, gamePrice;

        public SearchResultViewHolder(@NonNull View itemView) {
            super(itemView);
            gameImage = itemView.findViewById(R.id.gameImage);
            gameName = itemView.findViewById(R.id.gameName);
            gameGenre = itemView.findViewById(R.id.gameGenre);
            gameRating = itemView.findViewById(R.id.gameRating);
            gamePrice = itemView.findViewById(R.id.gamePrice);
        }

        public void bind(Game game) {
            gameName.setText(game.getName());
            gameGenre.setText(game.getGenre());
            gameRating.setText(String.format("%.1f", game.getRating()));

            // Price
            if (game.isFree()) {
                gamePrice.setText(R.string.free);
            } else {
                gamePrice.setText(String.format("$%.2f", game.getPrice()));
            }

            // Load image
            Glide.with(itemView.getContext())
                    .load(game.getImageUrl())
                    .centerCrop()
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .placeholder(R.drawable.ic_launcher_foreground)
                    .into(gameImage);

            // Click listener
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onGameClick(game);
                }
            });
        }
    }
}
