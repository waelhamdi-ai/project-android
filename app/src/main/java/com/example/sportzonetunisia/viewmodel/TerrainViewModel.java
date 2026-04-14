package com.example.sportzonetunisia.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.sportzonetunisia.model.Terrain;
import com.example.sportzonetunisia.repository.TerrainRepository;

import java.util.List;

/**
 * ViewModel for terrain data. Handles all UI-related data logic
 * and survives configuration changes (e.g., screen rotation).
 */
public class TerrainViewModel extends AndroidViewModel {

    private final TerrainRepository repository;
    private final LiveData<List<Terrain>> allTerrains;

    // Current displayed terrains (can be filtered or full list)
    private final MediatorLiveData<List<Terrain>> displayedTerrains = new MediatorLiveData<>();
    private LiveData<List<Terrain>> currentSource;

    // Current search query
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");

    // Currently selected sport filter chip
    private final MutableLiveData<String> selectedSport = new MutableLiveData<>(null);

    public TerrainViewModel(@NonNull Application application) {
        super(application);
        repository = new TerrainRepository(application);
        allTerrains = repository.getAllTerrains();

        // Default: show all terrains
        currentSource = allTerrains;
        displayedTerrains.addSource(allTerrains, displayedTerrains::setValue);
    }

    // --- Getters ---

    public LiveData<List<Terrain>> getAllTerrains() {
        return allTerrains;
    }

    public LiveData<List<Terrain>> getDisplayedTerrains() {
        return displayedTerrains;
    }

    public LiveData<Terrain> getTerrainById(int id) {
        return repository.getTerrainById(id);
    }

    public MutableLiveData<String> getSearchQuery() {
        return searchQuery;
    }

    public MutableLiveData<String> getSelectedSport() {
        return selectedSport;
    }

    // --- Search ---

    /** Search terrains by name. Pass empty/null to show all. */
    public void searchByName(String query) {
        searchQuery.setValue(query);
        switchSource(
                (query == null || query.trim().isEmpty())
                        ? allTerrains
                        : repository.searchByName(query)
        );
    }

    // --- Sport chip filter ---

    /** Filter by sport type. Pass null to show all. */
    public void filterBySport(String sport) {
        selectedSport.setValue(sport);
        switchSource(
                (sport == null)
                        ? allTerrains
                        : repository.getTerrainsBySport(sport)
        );
    }

    // --- Advanced filter ---

    /** Apply combined filters from the FilterBottomSheet */
    public void applyFilters(String sport, String region, double maxPrice,
                             float minRating, String surface,
                             boolean hasLighting, boolean hasParking,
                             boolean hasShowers) {
        switchSource(repository.getFilteredTerrains(
                sport, region, maxPrice, minRating, surface,
                hasLighting, hasParking, hasShowers
        ));
    }

    /** Reset all filters and show all terrains */
    public void resetFilters() {
        selectedSport.setValue(null);
        searchQuery.setValue("");
        switchSource(allTerrains);
    }

    // --- CRUD ---

    public void insert(Terrain terrain) {
        repository.insert(terrain);
    }

    public void update(Terrain terrain) {
        repository.update(terrain);
    }

    public void delete(Terrain terrain) {
        repository.delete(terrain);
    }

    public void deleteById(int id) {
        repository.deleteById(id);
    }

    // --- Helper: swap the LiveData source feeding displayedTerrains ---

    private void switchSource(LiveData<List<Terrain>> newSource) {
        if (currentSource != null) {
            displayedTerrains.removeSource(currentSource);
        }
        currentSource = newSource;
        displayedTerrains.addSource(currentSource, displayedTerrains::setValue);
    }
}
