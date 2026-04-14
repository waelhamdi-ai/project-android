package com.example.sportzonetunisia.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.sportzonetunisia.model.Terrain;

import java.util.List;

/**
 * Data Access Object for the Terrain entity.
 * Provides methods for CRUD operations and filtered queries.
 */
@Dao
public interface TerrainDao {

    @Insert
    void insert(Terrain terrain);

    @Update
    void update(Terrain terrain);

    @Delete
    void delete(Terrain terrain);

    @Query("DELETE FROM terrains WHERE id = :id")
    void deleteById(int id);

    /** Get all terrains ordered by rating (best first) */
    @Query("SELECT * FROM terrains ORDER BY rating DESC")
    LiveData<List<Terrain>> getAllTerrains();

    /** Get a single terrain by ID */
    @Query("SELECT * FROM terrains WHERE id = :id LIMIT 1")
    LiveData<Terrain> getTerrainById(int id);

    /** Search terrains by name (case-insensitive) */
    @Query("SELECT * FROM terrains WHERE LOWER(name) LIKE '%' || LOWER(:query) || '%' ORDER BY rating DESC")
    LiveData<List<Terrain>> searchByName(String query);

    /** Get terrains by sport type */
    @Query("SELECT * FROM terrains WHERE sport = :sport ORDER BY rating DESC")
    LiveData<List<Terrain>> getTerrainsBySport(String sport);

    /** Combined filter query — all fields optional via SQL logic */
    @Query("SELECT * FROM terrains WHERE " +
            "(:sport IS NULL OR sport = :sport) AND " +
            "(:region IS NULL OR region = :region) AND " +
            "(:maxPrice <= 0 OR pricePerHour <= :maxPrice) AND " +
            "(:minRating <= 0 OR rating >= :minRating) AND " +
            "(:surface IS NULL OR surface = :surface) AND " +
            "(:hasLighting = 0 OR hasLighting = 1) AND " +
            "(:hasParking = 0 OR hasParking = 1) AND " +
            "(:hasShowers = 0 OR hasShowers = 1) " +
            "ORDER BY rating DESC")
    LiveData<List<Terrain>> getFilteredTerrains(
            String sport,
            String region,
            double maxPrice,
            float minRating,
            String surface,
            boolean hasLighting,
            boolean hasParking,
            boolean hasShowers
    );

    /** Count terrains (used internally) */
    @Query("SELECT COUNT(*) FROM terrains")
    int getCount();
}
