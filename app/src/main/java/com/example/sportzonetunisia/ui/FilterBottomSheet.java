package com.example.sportzonetunisia.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.sportzonetunisia.R;
import com.example.sportzonetunisia.utils.Constants;
import com.example.sportzonetunisia.viewmodel.TerrainViewModel;
import com.example.sportzonetunisia.viewmodel.TerrainViewModelFactory;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.slider.Slider;
import com.google.android.material.switchmaterial.SwitchMaterial;

/**
 * Bottom sheet dialog for advanced terrain filtering.
 * Allows filtering by region, sport, price, surface, amenities, and rating.
 */
public class FilterBottomSheet extends BottomSheetDialogFragment {

    private TerrainViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_filter, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Get shared ViewModel from the activity
        TerrainViewModelFactory factory = new TerrainViewModelFactory(requireActivity().getApplication());
        viewModel = new ViewModelProvider(requireActivity(), factory).get(TerrainViewModel.class);

        // Bind views
        Spinner spinnerRegion = view.findViewById(R.id.spinner_filter_region);
        RadioGroup rgSport = view.findViewById(R.id.rg_sport);
        RadioGroup rgSport2 = view.findViewById(R.id.rg_sport_2);
        Slider sliderPrice = view.findViewById(R.id.slider_price);
        TextView tvPriceValue = view.findViewById(R.id.tv_price_value);
        CheckBox cbGazonNaturel = view.findViewById(R.id.cb_gazon_naturel);
        CheckBox cbGazonSynthetique = view.findViewById(R.id.cb_gazon_synthetique);
        CheckBox cbBeton = view.findViewById(R.id.cb_beton);
        CheckBox cbResine = view.findViewById(R.id.cb_resine);
        SwitchMaterial switchLighting = view.findViewById(R.id.switch_filter_lighting);
        SwitchMaterial switchParking = view.findViewById(R.id.switch_filter_parking);
        SwitchMaterial switchShowers = view.findViewById(R.id.switch_filter_showers);
        RatingBar ratingBar = view.findViewById(R.id.rating_bar_filter);

        // Update price display as slider changes
        sliderPrice.addOnChangeListener((slider, value, fromUser) ->
                tvPriceValue.setText(String.format("%d DT", (int) value)));

        // Make the two radio groups act as one (clear the other when one is selected)
        rgSport.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId != -1) {
                rgSport2.clearCheck();
            }
        });
        rgSport2.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId != -1) {
                rgSport.clearCheck();
            }
        });

        // Apply button
        view.findViewById(R.id.btn_apply).setOnClickListener(v -> {
            // Get sport
            String sport = getSelectedSport(rgSport, rgSport2);

            // Get region
            String region = null;
            int regionPos = spinnerRegion.getSelectedItemPosition();
            if (regionPos > 0) {
                region = spinnerRegion.getSelectedItem().toString();
            }

            // Get price
            double maxPrice = sliderPrice.getValue();

            // Get rating
            float minRating = ratingBar.getRating();

            // Get surface (use first checked, or null)
            String surface = null;
            if (cbGazonNaturel.isChecked()) surface = Constants.SURFACE_GAZON_NATUREL;
            else if (cbGazonSynthetique.isChecked()) surface = Constants.SURFACE_GAZON_SYNTHETIQUE;
            else if (cbBeton.isChecked()) surface = Constants.SURFACE_BETON;
            else if (cbResine.isChecked()) surface = Constants.SURFACE_RESINE;

            // Get amenities
            boolean hasLighting = switchLighting.isChecked();
            boolean hasParking = switchParking.isChecked();
            boolean hasShowers = switchShowers.isChecked();

            viewModel.applyFilters(sport, region, maxPrice, minRating,
                    surface, hasLighting, hasParking, hasShowers);
            dismiss();
        });

        // Reset button
        view.findViewById(R.id.btn_reset).setOnClickListener(v -> {
            spinnerRegion.setSelection(0);
            rgSport.check(R.id.rb_all);
            sliderPrice.setValue(100);
            cbGazonNaturel.setChecked(false);
            cbGazonSynthetique.setChecked(false);
            cbBeton.setChecked(false);
            cbResine.setChecked(false);
            switchLighting.setChecked(false);
            switchParking.setChecked(false);
            switchShowers.setChecked(false);
            ratingBar.setRating(0);
            viewModel.resetFilters();
            dismiss();
        });
    }

    /** Determine which sport radio button is selected across both RadioGroups */
    private String getSelectedSport(RadioGroup rg1, RadioGroup rg2) {
        int checkedId1 = rg1.getCheckedRadioButtonId();
        int checkedId2 = rg2.getCheckedRadioButtonId();

        if (checkedId1 == R.id.rb_all) return null;
        if (checkedId1 == R.id.rb_football) return Constants.SPORT_FOOTBALL;
        if (checkedId1 == R.id.rb_padel) return Constants.SPORT_PADEL;
        if (checkedId2 == R.id.rb_basketball) return Constants.SPORT_BASKETBALL;
        if (checkedId2 == R.id.rb_tennis) return Constants.SPORT_TENNIS;
        return null;
    }
}
