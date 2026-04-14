package com.example.sportzonetunisia.utils;

/**
 * Application-wide constants for the SportZone Tunisia app.
 */
public final class Constants {

    private Constants() {} // Prevent instantiation

    // Sport types (must match database values)
    public static final String SPORT_FOOTBALL = "football";
    public static final String SPORT_PADEL = "padel";
    public static final String SPORT_BASKETBALL = "basketball";
    public static final String SPORT_TENNIS = "tennis";

    // Surface types
    public static final String SURFACE_GAZON_NATUREL = "Gazon naturel";
    public static final String SURFACE_GAZON_SYNTHETIQUE = "Gazon synthétique";
    public static final String SURFACE_BETON = "Béton";
    public static final String SURFACE_RESINE = "Résine";

    // Regions
    public static final String REGION_TUNIS = "Tunis";
    public static final String REGION_SFAX = "Sfax";
    public static final String REGION_SOUSSE = "Sousse";
    public static final String REGION_BIZERTE = "Bizerte";
    public static final String REGION_NABEUL = "Nabeul";
    public static final String REGION_DJERBA = "Djerba";
    public static final String REGION_GAFSA = "Gafsa";

    // Navigation argument keys
    public static final String ARG_TERRAIN_ID = "terrain_id";

    // Default map center (Tunisia)
    public static final double TUNISIA_CENTER_LAT = 34.0;
    public static final double TUNISIA_CENTER_LNG = 9.0;
    public static final float TUNISIA_DEFAULT_ZOOM = 6.5f;

    // Splash delay in milliseconds
    public static final long SPLASH_DELAY_MS = 2000L;
}
