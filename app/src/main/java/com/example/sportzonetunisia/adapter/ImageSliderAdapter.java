package com.example.sportzonetunisia.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.example.sportzonetunisia.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for the image slider (ViewPager2) on the terrain detail screen.
 * Displays terrain images loaded via Glide.
 */
public class ImageSliderAdapter extends RecyclerView.Adapter<ImageSliderAdapter.SlideViewHolder> {

    private final List<String> imageUrls = new ArrayList<>();

    public void setImageUrls(List<String> urls) {
        imageUrls.clear();
        if (urls != null) {
            imageUrls.addAll(urls);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SlideViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_image_slide, parent, false);
        return new SlideViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SlideViewHolder holder, int position) {
        holder.bind(imageUrls.get(position));
    }

    @Override
    public int getItemCount() {
        return imageUrls.size();
    }

    static class SlideViewHolder extends RecyclerView.ViewHolder {

        private final ImageView imageView;

        SlideViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.iv_slide_image);
        }

        void bind(String url) {
            Glide.with(itemView.getContext())
                    .load(url.trim())
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .placeholder(R.drawable.placeholder_terrain)
                    .error(R.drawable.placeholder_terrain)
                    .centerCrop()
                    .into(imageView);
        }
    }
}
