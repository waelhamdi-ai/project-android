package com.example.sportzonetunisia.ui;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.example.sportzonetunisia.R;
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

import java.util.List;

/**
 * Fragment displaying all terrains on an OpenStreetMap.
 * Markers use sport-type icons.
 * Tapping a marker info window navigates to the terrain detail.
 */
public class MapFragment extends Fragment {

    private TerrainViewModel viewModel;
    private MapView mapView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        Configuration.getInstance().setUserAgentValue(
                requireContext().getPackageName());
        return inflater.inflate(R.layout.fragment_map, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TerrainViewModelFactory factory = new TerrainViewModelFactory(requireActivity().getApplication());
        viewModel = new ViewModelProvider(requireActivity(), factory).get(TerrainViewModel.class);

        // Set up OSMDroid map
        mapView = view.findViewById(R.id.map_view);
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);

        // Center on Tunisia
        IMapController controller = mapView.getController();
        controller.setZoom(7.0);
        GeoPoint tunisia = new GeoPoint(Constants.TUNISIA_CENTER_LAT, Constants.TUNISIA_CENTER_LNG);
        controller.setCenter(tunisia);

        // Observe terrains and add markers
        viewModel.getAllTerrains().observe(getViewLifecycleOwner(), this::addMarkersToMap);
    }

    /** Add a marker for each terrain with sport icon */
    private void addMarkersToMap(List<Terrain> terrains) {
        if (mapView == null || terrains == null) return;

        mapView.getOverlays().clear();

        for (Terrain terrain : terrains) {
            GeoPoint position = new GeoPoint(terrain.getLatitude(), terrain.getLongitude());

            Marker marker = new Marker(mapView);
            marker.setPosition(position);
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            marker.setTitle(terrain.getName());
            marker.setSnippet(String.format("%s - %d DT/h",
                    terrain.getSport(), (int) terrain.getPricePerHour()));

            // Set marker icon based on sport type
            Drawable icon = getMarkerIcon(terrain.getSport());
            if (icon != null) {
                marker.setIcon(icon);
            }

            // Tap marker info → navigate to detail
            int terrainId = terrain.getId();
            marker.setOnMarkerClickListener((m, mv) -> {
                m.showInfoWindow();
                return true;
            });

            // When user taps the info bubble, navigate to detail
            marker.setInfoWindow(new org.osmdroid.views.overlay.infowindow.BasicInfoWindow(
                    org.osmdroid.library.R.layout.bonuspack_bubble, mapView) {
                @Override
                public void onOpen(Object item) {
                    super.onOpen(item);
                    mView.setOnClickListener(v -> {
                        Bundle args = new Bundle();
                        args.putInt(Constants.ARG_TERRAIN_ID, terrainId);
                        Navigation.findNavController(requireView())
                                .navigate(R.id.action_map_to_detail, args);
                    });
                }
            });

            mapView.getOverlays().add(marker);
        }

        mapView.invalidate();
    }

    /** Return a drawable icon based on the sport type */
    private Drawable getMarkerIcon(String sport) {
        if (sport == null) return null;
        int resId;
        switch (sport) {
            case "football":
                resId = R.drawable.ic_football;
                break;
            case "padel":
                resId = R.drawable.ic_padel;
                break;
            case "basketball":
                resId = R.drawable.ic_basketball;
                break;
            case "tennis":
                resId = R.drawable.ic_tennis;
                break;
            default:
                return null;
        }
        return ContextCompat.getDrawable(requireContext(), resId);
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
