package com.example.sportzonetunisia.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sportzonetunisia.R;
import com.example.sportzonetunisia.adapter.TerrainAdapter;
import com.example.sportzonetunisia.model.Terrain;
import com.example.sportzonetunisia.utils.Constants;
import com.example.sportzonetunisia.viewmodel.TerrainViewModel;
import com.example.sportzonetunisia.viewmodel.TerrainViewModelFactory;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Home screen fragment showing the list of terrains with search and sport-type chips.
 */
public class HomeFragment extends Fragment implements TerrainAdapter.OnTerrainClickListener {

    private TerrainViewModel viewModel;
    private TerrainAdapter adapter;
    private RecyclerView rvTerrains;
    private LinearLayout layoutEmptyState;
    private EditText etSearch;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize ViewModel
        TerrainViewModelFactory factory = new TerrainViewModelFactory(requireActivity().getApplication());
        viewModel = new ViewModelProvider(requireActivity(), factory).get(TerrainViewModel.class);

        // Bind views
        rvTerrains = view.findViewById(R.id.rv_terrains);
        layoutEmptyState = view.findViewById(R.id.layout_empty_state);
        etSearch = view.findViewById(R.id.et_search);
        FloatingActionButton fabAdd = view.findViewById(R.id.fab_add_terrain);
        ChipGroup chipGroup = view.findViewById(R.id.chip_group_sports);
        View btnFilter = view.findViewById(R.id.btn_filter);
        TextView tvWelcome = view.findViewById(R.id.tv_welcome);

        // Show welcome message with user name
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null && user.getDisplayName() != null && !user.getDisplayName().isEmpty()) {
            tvWelcome.setText(getString(R.string.home_welcome, user.getDisplayName()));
        } else {
            tvWelcome.setText(R.string.home_welcome_default);
        }

        // Set up RecyclerView
        adapter = new TerrainAdapter(this);
        rvTerrains.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvTerrains.setAdapter(adapter);

        // Observe displayed terrains
        viewModel.getDisplayedTerrains().observe(getViewLifecycleOwner(), terrains -> {
            adapter.submitList(terrains);
            if (terrains == null || terrains.isEmpty()) {
                rvTerrains.setVisibility(View.GONE);
                layoutEmptyState.setVisibility(View.VISIBLE);
            } else {
                rvTerrains.setVisibility(View.VISIBLE);
                layoutEmptyState.setVisibility(View.GONE);
            }
        });

        // Search bar text change
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.searchByName(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Sport filter chips
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                viewModel.filterBySport(null);
                return;
            }
            int checkedId = checkedIds.get(0);
            if (checkedId == R.id.chip_all) {
                viewModel.filterBySport(null);
            } else if (checkedId == R.id.chip_football) {
                viewModel.filterBySport(Constants.SPORT_FOOTBALL);
            } else if (checkedId == R.id.chip_padel) {
                viewModel.filterBySport(Constants.SPORT_PADEL);
            } else if (checkedId == R.id.chip_basketball) {
                viewModel.filterBySport(Constants.SPORT_BASKETBALL);
            } else if (checkedId == R.id.chip_tennis) {
                viewModel.filterBySport(Constants.SPORT_TENNIS);
            }
        });

        // Filter button → show FilterBottomSheet
        btnFilter.setOnClickListener(v -> {
            FilterBottomSheet filterSheet = new FilterBottomSheet();
            filterSheet.show(getChildFragmentManager(), "FilterBottomSheet");
        });

        // FAB → add terrain
        fabAdd.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_home_to_add));
    }

    @Override
    public void onTerrainClick(Terrain terrain) {
        Bundle args = new Bundle();
        args.putInt(Constants.ARG_TERRAIN_ID, terrain.getId());
        Navigation.findNavController(requireView())
                .navigate(R.id.action_home_to_detail, args);
    }
}
