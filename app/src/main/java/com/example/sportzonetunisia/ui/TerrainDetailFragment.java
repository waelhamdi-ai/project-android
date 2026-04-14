package com.example.sportzonetunisia.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.viewpager2.widget.ViewPager2;

import com.example.sportzonetunisia.R;
import com.example.sportzonetunisia.adapter.ImageSliderAdapter;
import com.example.sportzonetunisia.model.Terrain;
import com.example.sportzonetunisia.utils.Constants;
import com.example.sportzonetunisia.viewmodel.TerrainViewModel;
import com.example.sportzonetunisia.viewmodel.TerrainViewModelFactory;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Fragment displaying detailed information about a single terrain.
 * Includes image slider, amenities, contact buttons, and an embedded map.
 */
public class TerrainDetailFragment extends Fragment {

    private TerrainViewModel viewModel;
    private Terrain currentTerrain;
    private ImageSliderAdapter sliderAdapter;
    private MapView mapView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        Configuration.getInstance().setUserAgentValue(
                requireContext().getPackageName());
        return inflater.inflate(R.layout.fragment_terrain_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TerrainViewModelFactory factory = new TerrainViewModelFactory(requireActivity().getApplication());
        viewModel = new ViewModelProvider(requireActivity(), factory).get(TerrainViewModel.class);

        // Get terrain ID from arguments
        int terrainId = getArguments() != null ?
                getArguments().getInt(Constants.ARG_TERRAIN_ID, -1) : -1;

        if (terrainId == -1) {
            Navigation.findNavController(view).popBackStack();
            return;
        }

        // Set up image slider
        ViewPager2 vpImages = view.findViewById(R.id.vp_images);
        sliderAdapter = new ImageSliderAdapter();
        vpImages.setAdapter(sliderAdapter);

        // Dots indicator
        LinearLayout layoutDots = view.findViewById(R.id.layout_dots);
        vpImages.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateDots(layoutDots, sliderAdapter.getItemCount(), position);
            }
        });

        // Set up the embedded map
        mapView = view.findViewById(R.id.map_detail);
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(false);

        // Observe terrain data
        viewModel.getTerrainById(terrainId).observe(getViewLifecycleOwner(), terrain -> {
            if (terrain == null) return;
            currentTerrain = terrain;
            bindTerrainData(view, terrain);
        });

        // Edit button
        ImageButton btnEdit = view.findViewById(R.id.btn_edit);
        btnEdit.setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putInt(Constants.ARG_TERRAIN_ID, terrainId);
            Navigation.findNavController(v).navigate(R.id.action_detail_to_edit, args);
        });

        // Delete button
        ImageButton btnDelete = view.findViewById(R.id.btn_delete);
        btnDelete.setOnClickListener(v -> showDeleteConfirmation(view));

        // Contact buttons
        view.findViewById(R.id.btn_call).setOnClickListener(v -> {
            if (currentTerrain != null && currentTerrain.getPhone() != null) {
                Intent intent = new Intent(Intent.ACTION_DIAL,
                        Uri.parse("tel:" + currentTerrain.getPhone()));
                startActivity(intent);
            }
        });

        view.findViewById(R.id.btn_whatsapp).setOnClickListener(v -> {
            if (currentTerrain != null && currentTerrain.getWhatsapp() != null) {
                String url = "https://wa.me/" + currentTerrain.getWhatsapp().replace("+", "");
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            }
        });

        view.findViewById(R.id.btn_facebook).setOnClickListener(v -> {
            if (currentTerrain != null && currentTerrain.getFacebook() != null) {
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse(currentTerrain.getFacebook())));
            }
        });

        view.findViewById(R.id.btn_instagram).setOnClickListener(v -> {
            if (currentTerrain != null && currentTerrain.getInstagram() != null) {
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse(currentTerrain.getInstagram())));
            }
        });

        // Directions button
        view.findViewById(R.id.btn_directions).setOnClickListener(v -> {
            if (currentTerrain != null) {
                String uri = "google.navigation:q=" +
                        currentTerrain.getLatitude() + "," + currentTerrain.getLongitude();
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
                intent.setPackage("com.google.android.apps.maps");
                if (intent.resolveActivity(requireActivity().getPackageManager()) != null) {
                    startActivity(intent);
                } else {
                    // Fallback: open in browser with geo URI
                    String geoUri = "geo:" + currentTerrain.getLatitude() + "," +
                            currentTerrain.getLongitude() + "?q=" +
                            currentTerrain.getLatitude() + "," + currentTerrain.getLongitude();
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(geoUri)));
                }
            }
        });
    }

    /** Populate all views with terrain data */
    private void bindTerrainData(View view, Terrain terrain) {
        // Images
        if (terrain.getImageUrls() != null && !terrain.getImageUrls().isEmpty()) {
            List<String> urls = Arrays.stream(terrain.getImageUrls().split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
            sliderAdapter.setImageUrls(urls);

            LinearLayout layoutDots = view.findViewById(R.id.layout_dots);
            updateDots(layoutDots, urls.size(), 0);
        }

        // Name + sport badge
        TextView tvName = view.findViewById(R.id.tv_detail_name);
        tvName.setText(terrain.getName());

        TextView tvSportBadge = view.findViewById(R.id.tv_sport_badge);
        tvSportBadge.setText(terrain.getSport().substring(0, 1).toUpperCase()
                + terrain.getSport().substring(1));

        // Location
        TextView tvLocation = view.findViewById(R.id.tv_detail_location);
        tvLocation.setText(terrain.getCity() + ", " + terrain.getRegion());

        // Rating
        RatingBar ratingBar = view.findViewById(R.id.rating_bar_detail);
        ratingBar.setRating(terrain.getRating());
        TextView tvRating = view.findViewById(R.id.tv_rating_value);
        tvRating.setText(String.valueOf(terrain.getRating()));

        // Description
        TextView tvDescription = view.findViewById(R.id.tv_detail_description);
        tvDescription.setText(terrain.getDescription());

        // Amenities (grey out if not available)
        ImageView ivLighting = view.findViewById(R.id.iv_lighting);
        ImageView ivParking = view.findViewById(R.id.iv_parking);
        ImageView ivShowers = view.findViewById(R.id.iv_showers);
        ivLighting.setAlpha(terrain.isHasLighting() ? 1.0f : 0.3f);
        ivParking.setAlpha(terrain.isHasParking() ? 1.0f : 0.3f);
        ivShowers.setAlpha(terrain.isHasShowers() ? 1.0f : 0.3f);

        // Price
        TextView tvPrice = view.findViewById(R.id.tv_detail_price);
        tvPrice.setText(String.format("%d DT/h", (int) terrain.getPricePerHour()));

        // Surface
        TextView tvSurface = view.findViewById(R.id.tv_detail_surface);
        tvSurface.setText(terrain.getSurface());

        // Map
        setupDetailMap(terrain);
    }

    /** Initialize the embedded map with a marker at the terrain location */
    private void setupDetailMap(Terrain terrain) {
        if (mapView == null) return;

        GeoPoint location = new GeoPoint(terrain.getLatitude(), terrain.getLongitude());

        IMapController controller = mapView.getController();
        controller.setZoom(15.0);
        controller.setCenter(location);

        // Add marker
        mapView.getOverlays().clear();
        Marker marker = new Marker(mapView);
        marker.setPosition(location);
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marker.setTitle(terrain.getName());
        mapView.getOverlays().add(marker);
        mapView.invalidate();
    }

    /** Show a confirmation dialog before deleting */
    private void showDeleteConfirmation(View view) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.confirm_delete)
                .setMessage(R.string.confirm_delete_message)
                .setPositiveButton(R.string.yes, (dialog, which) -> {
                    if (currentTerrain != null) {
                        viewModel.delete(currentTerrain);
                        Toast.makeText(requireContext(),
                                R.string.terrain_deleted, Toast.LENGTH_SHORT).show();
                        Navigation.findNavController(view).popBackStack();
                    }
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }

    /** Create/update dot indicators for the image slider */
    private void updateDots(LinearLayout container, int count, int selected) {
        container.removeAllViews();
        for (int i = 0; i < count; i++) {
            View dot = new View(requireContext());
            int size = (i == selected) ? 10 : 8;
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    dpToPx(size), dpToPx(size));
            params.setMargins(dpToPx(4), 0, dpToPx(4), 0);
            dot.setLayoutParams(params);
            dot.setBackgroundResource(i == selected ?
                    android.R.drawable.radiobutton_on_background :
                    android.R.drawable.radiobutton_off_background);
            container.addView(dot);
        }
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mapView != null) mapView.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mapView != null) mapView.onPause();
    }
}
