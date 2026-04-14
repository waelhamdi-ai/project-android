package com.example.sportzonetunisia.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Terrain entity representing a sport terrain in Tunisia.
 * Stored in the Room database.
 */
@Entity(tableName = "terrains")
public class Terrain {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String name;
    private String sport;       // football, padel, basketball, tennis
    private String city;
    private String region;      // Tunis, Sfax, Sousse, Bizerte, Nabeul, Djerba, Gafsa
    private double pricePerHour;
    private String surface;     // gazon naturel, gazon synthétique, béton, résine
    private boolean hasLighting;
    private boolean hasParking;
    private boolean hasShowers;
    private String phone;
    private String whatsapp;
    private String facebook;
    private String instagram;
    private double latitude;
    private double longitude;
    private float rating;
    private String imageUrls;   // comma-separated URLs
    private String description;

    // Default constructor required by Room
    public Terrain() {}

    // Full constructor (without id — auto-generated)
    public Terrain(String name, String sport, String city, String region,
                   double pricePerHour, String surface, boolean hasLighting,
                   boolean hasParking, boolean hasShowers, String phone,
                   String whatsapp, String facebook, String instagram,
                   double latitude, double longitude, float rating,
                   String imageUrls, String description) {
        this.name = name;
        this.sport = sport;
        this.city = city;
        this.region = region;
        this.pricePerHour = pricePerHour;
        this.surface = surface;
        this.hasLighting = hasLighting;
        this.hasParking = hasParking;
        this.hasShowers = hasShowers;
        this.phone = phone;
        this.whatsapp = whatsapp;
        this.facebook = facebook;
        this.instagram = instagram;
        this.latitude = latitude;
        this.longitude = longitude;
        this.rating = rating;
        this.imageUrls = imageUrls;
        this.description = description;
    }

    // --- Getters and Setters ---

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSport() { return sport; }
    public void setSport(String sport) { this.sport = sport; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public double getPricePerHour() { return pricePerHour; }
    public void setPricePerHour(double pricePerHour) { this.pricePerHour = pricePerHour; }

    public String getSurface() { return surface; }
    public void setSurface(String surface) { this.surface = surface; }

    public boolean isHasLighting() { return hasLighting; }
    public void setHasLighting(boolean hasLighting) { this.hasLighting = hasLighting; }

    public boolean isHasParking() { return hasParking; }
    public void setHasParking(boolean hasParking) { this.hasParking = hasParking; }

    public boolean isHasShowers() { return hasShowers; }
    public void setHasShowers(boolean hasShowers) { this.hasShowers = hasShowers; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getWhatsapp() { return whatsapp; }
    public void setWhatsapp(String whatsapp) { this.whatsapp = whatsapp; }

    public String getFacebook() { return facebook; }
    public void setFacebook(String facebook) { this.facebook = facebook; }

    public String getInstagram() { return instagram; }
    public void setInstagram(String instagram) { this.instagram = instagram; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }

    public String getImageUrls() { return imageUrls; }
    public void setImageUrls(String imageUrls) { this.imageUrls = imageUrls; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
