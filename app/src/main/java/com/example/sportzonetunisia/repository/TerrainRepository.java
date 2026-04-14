package com.example.sportzonetunisia.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.sportzonetunisia.database.AppDatabase;
import com.example.sportzonetunisia.database.TerrainDao;
import com.example.sportzonetunisia.model.Terrain;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Repository that abstracts data access from the ViewModel.
 * Uses ExecutorService for all background database write operations.
 */
public class TerrainRepository {

    private final TerrainDao terrainDao;
    private final LiveData<List<Terrain>> allTerrains;
    private final ExecutorService executor;

    public TerrainRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        terrainDao = db.terrainDao();
        allTerrains = terrainDao.getAllTerrains();
        executor = Executors.newSingleThreadExecutor();
    }

    /** Get all terrains as LiveData */
    public LiveData<List<Terrain>> getAllTerrains() {
        return allTerrains;
    }

    /** Get a single terrain by its ID */
    public LiveData<Terrain> getTerrainById(int id) {
        return terrainDao.getTerrainById(id);
    }

    /** Search terrains by name */
    public LiveData<List<Terrain>> searchByName(String query) {
        return terrainDao.searchByName(query);
    }

    /** Get terrains filtered by sport type */
    public LiveData<List<Terrain>> getTerrainsBySport(String sport) {
        return terrainDao.getTerrainsBySport(sport);
    }

    /** Get terrains with combined filters */
    public LiveData<List<Terrain>> getFilteredTerrains(
            String sport, String region, double maxPrice,
            float minRating, String surface,
            boolean hasLighting, boolean hasParking, boolean hasShowers) {
        return terrainDao.getFilteredTerrains(
                sport, region, maxPrice, minRating, surface,
                hasLighting, hasParking, hasShowers
        );
    }

    /** Insert a new terrain (background thread) */
    public void insert(Terrain terrain) {
        executor.execute(() -> terrainDao.insert(terrain));
    }

    /** Update an existing terrain (background thread) */
    public void update(Terrain terrain) {
        executor.execute(() -> terrainDao.update(terrain));
    }

    /** Delete a terrain (background thread) */
    public void delete(Terrain terrain) {
        executor.execute(() -> terrainDao.delete(terrain));
    }

    /** Delete a terrain by ID (background thread) */
    public void deleteById(int id) {
        executor.execute(() -> terrainDao.deleteById(id));
    }
}
