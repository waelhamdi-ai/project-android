package com.example.sportzonetunisia.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.example.sportzonetunisia.R;
import com.example.sportzonetunisia.model.Terrain;

/**
 * RecyclerView adapter for terrain cards on the home screen.
 * Uses ListAdapter with DiffUtil for efficient list updates.
 */
public class TerrainAdapter extends ListAdapter<Terrain, TerrainAdapter.TerrainViewHolder> {

    /** Callback interface for terrain card click events */
    public interface OnTerrainClickListener {
        void onTerrainClick(Terrain terrain);
    }

    private final OnTerrainClickListener listener;

    public TerrainAdapter(OnTerrainClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Terrain> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Terrain>() {
                @Override
                public boolean areItemsTheSame(@NonNull Terrain oldItem, @NonNull Terrain newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Terrain oldItem, @NonNull Terrain newItem) {
                    return oldItem.getName().equals(newItem.getName())
                            && oldItem.getSport().equals(newItem.getSport())
                            && oldItem.getCity().equals(newItem.getCity())
                            && oldItem.getPricePerHour() == newItem.getPricePerHour()
                            && oldItem.getRating() == newItem.getRating();
                }
            };

    @NonNull
    @Override
    public TerrainViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_terrain_card, parent, false);
        return new TerrainViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TerrainViewHolder holder, int position) {
        Terrain terrain = getItem(position);
        holder.bind(terrain, listener);
    }

    static class TerrainViewHolder extends RecyclerView.ViewHolder {

        private final ImageView ivCover;
        private final ImageView ivSportIcon;
        private final TextView tvName;
        private final TextView tvCity;
        private final TextView tvPrice;
        private final TextView tvBadge;
        private final RatingBar ratingBar;

        TerrainViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCover = itemView.findViewById(R.id.iv_terrain_cover);
            ivSportIcon = itemView.findViewById(R.id.iv_sport_icon);
            tvName = itemView.findViewById(R.id.tv_terrain_name);
            tvCity = itemView.findViewById(R.id.tv_terrain_city);
            tvPrice = itemView.findViewById(R.id.tv_terrain_price);
            tvBadge = itemView.findViewById(R.id.tv_available_badge);
            ratingBar = itemView.findViewById(R.id.rating_bar_terrain);
        }

        void bind(Terrain terrain, OnTerrainClickListener listener) {
            tvName.setText(terrain.getName());
            tvCity.setText(terrain.getCity());
            tvPrice.setText(String.format("%s DT/h", String.valueOf((int) terrain.getPricePerHour())));
            ratingBar.setRating(terrain.getRating());
            tvBadge.setVisibility(View.VISIBLE);

            // Set sport icon
            switch (terrain.getSport()) {
                case "football":
                    ivSportIcon.setImageResource(R.drawable.ic_football);
                    break;
                case "padel":
                    ivSportIcon.setImageResource(R.drawable.ic_padel);
                    break;
                case "basketball":
                    ivSportIcon.setImageResource(R.drawable.ic_basketball);
                    break;
                case "tennis":
                    ivSportIcon.setImageResource(R.drawable.ic_tennis);
                    break;
            }

            // Load cover image with Glide
            String imageUrl = "";
            if (terrain.getImageUrls() != null && !terrain.getImageUrls().isEmpty()) {
                imageUrl = terrain.getImageUrls().split(",")[0].trim();
            }

            Glide.with(itemView.getContext())
                    .load(imageUrl)
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .placeholder(R.drawable.placeholder_terrain)
                    .error(R.drawable.placeholder_terrain)
                    .centerCrop()
                    .into(ivCover);

            // Click listener
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onTerrainClick(terrain);
                }
            });
        }
    }
}
