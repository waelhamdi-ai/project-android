package com.example.sportzonetunisia.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.sportzonetunisia.model.Terrain;

/**
 * Room database singleton for the SportZone Tunisia app.
 * Uses DatabaseCallback to pre-populate with sample terrains on first creation.
 */
@Database(entities = {Terrain.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract TerrainDao terrainDao();

    /**
     * Returns the singleton database instance.
     * Uses double-checked locking for thread safety.
     */
    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "sportzone_database"
                            )
                            .addCallback(new DatabaseCallback(context))
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
