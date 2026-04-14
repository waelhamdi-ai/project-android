package com.example.sportzonetunisia.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.example.sportzonetunisia.R;
import com.example.sportzonetunisia.model.Terrain;
import com.example.sportzonetunisia.utils.Constants;
import com.example.sportzonetunisia.viewmodel.TerrainViewModel;
import com.example.sportzonetunisia.viewmodel.TerrainViewModelFactory;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.events.MapEventsReceiver;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.MapEventsOverlay;
import org.osmdroid.views.overlay.Marker;

/**
 * Fragment for adding a new terrain or editing an existing one.
 * Includes a form with all terrain fields and an OSMDroid location picker map.
 */
public class AddTerrainFragment extends Fragment {

    private TerrainViewModel viewModel;
    private Terrain editingTerrain = null;
    private boolean isEditMode = false;

    // Form fields
    private TextInputEditText etName, etCity, etPrice, etPhone, etWhatsapp;
    private TextInputEditText etFacebook, etInstagram, etImageUrls, etDescription;
    private Spinner spinnerSport, spinnerRegion, spinnerSurface;
    private SwitchMaterial switchLighting, switchParking, switchShowers;
    private RatingBar ratingBar;
    private TextView tvLatLng, tvFormTitle;

    // Map location
    private double selectedLat = Constants.TUNISIA_CENTER_LAT;
    private double selectedLng = Constants.TUNISIA_CENTER_LNG;
    private MapView locationPickerMap;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        Configuration.getInstance().setUserAgentValue(
                requireContext().getPackageName());
        return inflater.inflate(R.layout.fragment_add_terrain, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TerrainViewModelFactory factory = new TerrainViewModelFactory(requireActivity().getApplication());
        viewModel = new ViewModelProvider(requireActivity(), factory).get(TerrainViewModel.class);

        bindViews(view);

        // Check if editing an existing terrain
        int terrainId = getArguments() != null ?
                getArguments().getInt(Constants.ARG_TERRAIN_ID, -1) : -1;

        if (terrainId != -1) {
            isEditMode = true;
            tvFormTitle.setText(R.string.edit_terrain_title);
            viewModel.getTerrainById(terrainId).observe(getViewLifecycleOwner(), terrain -> {
                if (terrain != null && editingTerrain == null) {
                    editingTerrain = terrain;
                    populateForm(terrain);
                }
            });
        }

        // Set up location picker map
        setupLocationPicker(view);

        // Save button
        view.findViewById(R.id.btn_save).setOnClickListener(v -> saveTerrain(view));
    }

    private void bindViews(View view) {
        tvFormTitle = view.findViewById(R.id.tv_form_title);
        etName = view.findViewById(R.id.et_name);
        etCity = view.findViewById(R.id.et_city);
        etPrice = view.findViewById(R.id.et_price);
        etPhone = view.findViewById(R.id.et_phone);
        etWhatsapp = view.findViewById(R.id.et_whatsapp);
        etFacebook = view.findViewById(R.id.et_facebook);
        etInstagram = view.findViewById(R.id.et_instagram);
        etImageUrls = view.findViewById(R.id.et_image_urls);
        etDescription = view.findViewById(R.id.et_description);
        spinnerSport = view.findViewById(R.id.spinner_sport);
        spinnerRegion = view.findViewById(R.id.spinner_region);
        spinnerSurface = view.findViewById(R.id.spinner_surface);
        switchLighting = view.findViewById(R.id.switch_lighting);
        switchParking = view.findViewById(R.id.switch_parking);
        switchShowers = view.findViewById(R.id.switch_showers);
        ratingBar = view.findViewById(R.id.rating_bar_input);
        tvLatLng = view.findViewById(R.id.tv_lat_lng);
    }

    /** Populate form fields with existing terrain data for editing */
    private void populateForm(Terrain terrain) {
        etName.setText(terrain.getName());
        etCity.setText(terrain.getCity());
        etPrice.setText(String.valueOf(terrain.getPricePerHour()));
        etPhone.setText(terrain.getPhone());
        etWhatsapp.setText(terrain.getWhatsapp());
        etFacebook.setText(terrain.getFacebook());
        etInstagram.setText(terrain.getInstagram());
        etImageUrls.setText(terrain.getImageUrls());
        etDescription.setText(terrain.getDescription());
        ratingBar.setRating(terrain.getRating());
        switchLighting.setChecked(terrain.isHasLighting());
        switchParking.setChecked(terrain.isHasParking());
        switchShowers.setChecked(terrain.isHasShowers());

        // Set spinners
        setSpinnerSelection(spinnerSport, terrain.getSport());
        setSpinnerSelection(spinnerRegion, terrain.getRegion());
        setSpinnerSelection(spinnerSurface, terrain.getSurface());

        // Set location
        selectedLat = terrain.getLatitude();
        selectedLng = terrain.getLongitude();
        tvLatLng.setText(String.format("Lat: %.4f, Lng: %.4f", selectedLat, selectedLng));

        // Update map marker
        if (locationPickerMap != null) {
            GeoPoint pos = new GeoPoint(selectedLat, selectedLng);
            updateMapMarker(pos);
            IMapController controller = locationPickerMap.getController();
            controller.setZoom(12.0);
            controller.setCenter(pos);
        }
    }

    /** Set up the OSMDroid location picker map (tap to select coordinates) */
    private void setupLocationPicker(View view) {
        locationPickerMap = view.findViewById(R.id.map_location_picker);
        locationPickerMap.setTileSource(TileSourceFactory.MAPNIK);
        locationPickerMap.setMultiTouchControls(true);

        IMapController controller = locationPickerMap.getController();
        GeoPoint defaultPos = new GeoPoint(selectedLat, selectedLng);
        controller.setZoom(isEditMode ? 12.0 : (double) Constants.TUNISIA_DEFAULT_ZOOM);
        controller.setCenter(defaultPos);

        // Add tap-to-select overlay
        MapEventsOverlay mapEventsOverlay = new MapEventsOverlay(new MapEventsReceiver() {
            @Override
            public boolean singleTapConfirmedHelper(GeoPoint p) {
                selectedLat = p.getLatitude();
                selectedLng = p.getLongitude();
                updateMapMarker(p);
                tvLatLng.setText(String.format("Lat: %.4f, Lng: %.4f",
                        selectedLat, selectedLng));
                return true;
            }

            @Override
            public boolean longPressHelper(GeoPoint p) {
                return false;
            }
        });
        locationPickerMap.getOverlays().add(0, mapEventsOverlay);
    }

    /** Update the marker on the location picker map */
    private void updateMapMarker(GeoPoint position) {
        // Remove old markers (keep events overlay at index 0)
        while (locationPickerMap.getOverlays().size() > 1) {
            locationPickerMap.getOverlays().remove(locationPickerMap.getOverlays().size() - 1);
        }

        Marker marker = new Marker(locationPickerMap);
        marker.setPosition(position);
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        locationPickerMap.getOverlays().add(marker);
        locationPickerMap.invalidate();
    }

    /** Validate and save the terrain */
    private void saveTerrain(View view) {
        String name = getText(etName);
        String city = getText(etCity);
        String priceStr = getText(etPrice);
        String phone = getText(etPhone);
        String whatsapp = getText(etWhatsapp);
        String facebook = getText(etFacebook);
        String instagram = getText(etInstagram);
        String imageUrls = getText(etImageUrls);
        String description = getText(etDescription);

        // Validation
        if (name.isEmpty()) {
            etName.setError(getString(R.string.field_required));
            return;
        }
        if (city.isEmpty()) {
            etCity.setError(getString(R.string.field_required));
            return;
        }
        if (priceStr.isEmpty()) {
            etPrice.setError(getString(R.string.field_required));
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceStr);
        } catch (NumberFormatException e) {
            etPrice.setError(getString(R.string.invalid_price));
            return;
        }

        // Get spinner values (skip "Tous" option for sport)
        String sport = spinnerSport.getSelectedItem().toString();
        if (sport.equals(getString(R.string.all))) {
            Toast.makeText(requireContext(), R.string.select_sport, Toast.LENGTH_SHORT).show();
            return;
        }
        sport = sport.toLowerCase();

        String region = spinnerRegion.getSelectedItem().toString();
        String surface = spinnerSurface.getSelectedItem().toString();

        // Build terrain object
        Terrain terrain = new Terrain(
                name, sport, city, region, price, surface,
                switchLighting.isChecked(), switchParking.isChecked(), switchShowers.isChecked(),
                phone, whatsapp, facebook, instagram,
                selectedLat, selectedLng, ratingBar.getRating(),
                imageUrls, description
        );

        if (isEditMode && editingTerrain != null) {
            terrain.setId(editingTerrain.getId());
            viewModel.update(terrain);
        } else {
            viewModel.insert(terrain);
        }

        Toast.makeText(requireContext(), R.string.terrain_saved, Toast.LENGTH_SHORT).show();
        Navigation.findNavController(view).popBackStack();
    }

    /** Helper to get trimmed text from an EditText */
    private String getText(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    /** Set a spinner to the item matching the given value */
    private void setSpinnerSelection(Spinner spinner, String value) {
        if (value == null) return;
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equalsIgnoreCase(value)) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (locationPickerMap != null) locationPickerMap.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (locationPickerMap != null) locationPickerMap.onPause();
    }
}
