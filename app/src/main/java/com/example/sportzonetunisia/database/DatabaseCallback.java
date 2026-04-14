package com.example.sportzonetunisia.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.sportzonetunisia.model.Terrain;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * RoomDatabase.Callback that pre-populates the database with
 * real Tunisian sport terrains on first creation.
 * All venues are real places verified from public directories.
 */
public class DatabaseCallback extends RoomDatabase.Callback {

    private final Context context;

    public DatabaseCallback(Context context) {
        this.context = context;
    }

    @Override
    public void onCreate(@NonNull SupportSQLiteDatabase db) {
        super.onCreate(db);
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            TerrainDao dao = AppDatabase.getInstance(context).terrainDao();

            // 1. IFoot La Marsa — Football (Real venue, La Marsa)
            dao.insert(new Terrain(
                    "IFoot La Marsa",
                    "football",
                    "La Marsa",
                    "Tunis",
                    60.0,
                    "Gazon synthétique",
                    true, true, true,
                    "+21625855112",
                    "+21625855112",
                    "https://facebook.com/iFootlamarsa",
                    "",
                    36.8699, 10.3179,
                    4.5f,
                    "https://images.unsplash.com/photo-1529900748604-07564a03e7a6?w=800",
                    "Terrain de football synthétique à La Marsa. Idéal pour les matchs entre amis et les entraînements. Réservation via la plateforme Wigo."
            ));

            // 2. Planet Foot Academy — Football (Real venue, Les Berges du Lac)
            dao.insert(new Terrain(
                    "Planet Foot Academy",
                    "football",
                    "Les Berges du Lac",
                    "Tunis",
                    70.0,
                    "Gazon synthétique",
                    true, true, true,
                    "+21626551000",
                    "+21626551000",
                    "https://facebook.com/planetfootacademy",
                    "",
                    36.8327, 10.2209,
                    4.7f,
                    "https://images.unsplash.com/photo-1575361204480-aadea25e6e68?w=800",
                    "Deux terrains de football aux normes internationales situés aux Berges du Lac. Gazon synthétique de qualité supérieure. Ouvert 7j/7 de 9h à 22h. Créneaux disponibles : 18h30-20h et 20h-21h30."
            ));

            // 3. AECOR Training Camp — Football (Real venue, Les Berges du Lac 1)
            dao.insert(new Terrain(
                    "AECOR Training Camp",
                    "football",
                    "Les Berges du Lac 1",
                    "Tunis",
                    90.0,
                    "Gazon synthétique",
                    true, true, true,
                    "+21620906906",
                    "+21620906906",
                    "https://facebook.com/aecortrainingcamp",
                    "https://instagram.com/aecortrainingcamp",
                    36.835, 10.243,
                    4.8f,
                    "https://images.unsplash.com/photo-1551958219-acbc608c6377?w=800",
                    "Centre d'entraînement multispot avec gazon FIFA Quality Pro par EdelGrass. 2 terrains de football professionnels. Réservation en ligne disponible. Possibilité de padel, gymnastique et boxe sur le même site."
            ));

            // 4. Lake Club — Football (Real venue, Les Berges du Lac)
            dao.insert(new Terrain(
                    "Lake Club",
                    "football",
                    "Les Berges du Lac",
                    "Tunis",
                    80.0,
                    "Gazon synthétique",
                    true, true, true,
                    "+21671655320",
                    "+21671655320",
                    "https://facebook.com/LakeClubTunisie",
                    "",
                    36.8361, 10.2443,
                    4.6f,
                    "https://images.unsplash.com/photo-1431324155629-1a6deb1dec8d?w=800",
                    "Complexe sportif avec deux terrains de football de 4ème génération, considérés parmi les meilleurs en Tunisie. Coaching professionnel disponible. Horaires : Lun-Ven 6h30-22h, Sam 6h30-18h, Dim 7h30-14h."
            ));

            // 5. Padel House Tunisia — Padel (Real venue, Ariana)
            dao.insert(new Terrain(
                    "Padel House Tunisia",
                    "padel",
                    "Ariana",
                    "Tunis",
                    20.0,
                    "Gazon synthétique",
                    true, true, false,
                    "+21622383383",
                    "+21622383383",
                    "https://facebook.com/Padel.House.TN",
                    "https://instagram.com/padel_house_tunisia",
                    36.86, 10.19,
                    4.4f,
                    "https://images.unsplash.com/photo-1554068865-24cecd4e34b8?w=800",
                    "3 terrains de padel couverts (10m x 20m) avec murs en verre et clôtures métalliques. Location de raquettes gratuite. Prix attractif : 20 DT la séance. Ouvert tous les jours de 8h à 2h du matin."
            ));

            // 6. Olympysky Padel — Padel (Real venue, Lac 2 Tunis)
            dao.insert(new Terrain(
                    "Olympysky Club",
                    "padel",
                    "Les Berges du Lac 2",
                    "Tunis",
                    65.0,
                    "Gazon synthétique",
                    true, true, true,
                    "+21624823330",
                    "+21629623010",
                    "https://facebook.com/olympysky",
                    "https://instagram.com/olympysky.gym",
                    36.83, 10.23,
                    4.7f,
                    "https://images.unsplash.com/photo-1612872087720-bb876e2e67d1?w=800",
                    "Premier club de padel en Tunisie situé aux Berges du Lac 2. Complexe multispot avec padel, football, salle de sport, piscine et spa. Académies de padel pour tous les niveaux. Réservation via app.olympysky.com."
            ));

            // 7. O Padel Nabeul — Padel (Real venue, Nabeul)
            dao.insert(new Terrain(
                    "O Padel Nabeul",
                    "padel",
                    "Nabeul",
                    "Nabeul",
                    35.0,
                    "Résine",
                    true, true, false,
                    "+21625291291",
                    "+21625291291",
                    "",
                    "https://instagram.com/opadel.nabeul",
                    36.45, 10.74,
                    4.5f,
                    "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?w=800",
                    "2 terrains de padel indoor panoramiques avec plafond de 10m. Surface officielle Mondo Supercourt du World Padel Tour. Parking intérieur disponible. Réservation en ligne sur openresa.com."
            ));

            // 8. Vamos Sport — Padel & Tennis (Real venue, Sfax)
            dao.insert(new Terrain(
                    "Vamos Sport",
                    "padel",
                    "Sfax",
                    "Sfax",
                    40.0,
                    "Gazon synthétique",
                    true, true, true,
                    "+21698510150",
                    "+21698510150",
                    "https://facebook.com/profile.php?id=61567060381941",
                    "",
                    34.74, 10.72,
                    4.3f,
                    "https://images.unsplash.com/photo-1554068865-24cecd4e34b8?w=800",
                    "Complexe sportif à Sfax sur la route de Teniour (km 7.5). Padel, tennis, gymnastique et basketball. Académie de tennis pour tous les niveaux. Formules pack disponibles."
            ));

            // 9. Tennis Club de Tunis — Tennis (Real venue, founded 1923)
            dao.insert(new Terrain(
                    "Tennis Club de Tunis",
                    "tennis",
                    "Tunis Centre",
                    "Tunis",
                    50.0,
                    "Résine",
                    true, true, true,
                    "+21671894487",
                    "+21671894487",
                    "https://facebook.com/tennisclubtunis",
                    "",
                    36.8258, 10.1824,
                    4.8f,
                    "https://images.unsplash.com/photo-1622279457486-62dcc4a431d6?w=800",
                    "Club historique fondé en 1923, situé Avenue Alain Savary. 11 courts en terre battue tous éclairés, dont un court central de 2500 places. Affilié à la Fédération Tunisienne de Tennis. Ouvert 7j/7 de 8h à 22h."
            ));

            // 10. Tennis Club de Carthage — Tennis (Real venue, founded 1942)
            dao.insert(new Terrain(
                    "Tennis Club de Carthage",
                    "tennis",
                    "Carthage",
                    "Tunis",
                    55.0,
                    "Résine",
                    true, true, true,
                    "+21671734129",
                    "+21671734129",
                    "https://facebook.com/TennisClubCarthage",
                    "",
                    36.8543, 10.3278,
                    4.6f,
                    "https://images.unsplash.com/photo-1595435934249-5df7ed86e1c0?w=800",
                    "Club de tennis fondé en 1942 avec une vue formidable sur le Golfe de Tunis. Réservation en créneaux de 1h30 de 8h à 23h. Ouvert tous les jours de 6h à 23h."
            ));

            // 11. Tennis Club de Bizerte — Tennis (Real venue, founded 1936)
            dao.insert(new Terrain(
                    "Tennis Club de Bizerte",
                    "tennis",
                    "Bizerte",
                    "Bizerte",
                    40.0,
                    "Résine",
                    true, true, false,
                    "+21658123000",
                    "+21658123000",
                    "https://facebook.com/tenniscbofficiel",
                    "",
                    37.2717, 9.8724,
                    4.2f,
                    "https://images.unsplash.com/photo-1554068865-24cecd4e34b8?w=800",
                    "Club historique fondé en 1936, situé dans les jardins de la municipalité de Bizerte. Affilié à la Fédération Tunisienne de Tennis. Ouvert 7j/7 de 7h à 22h."
            ));

            // 12. Le Club Gammarth — Padel (Real venue, Gammarth)
            dao.insert(new Terrain(
                    "Le Club Gammarth",
                    "padel",
                    "Gammarth",
                    "Tunis",
                    75.0,
                    "Gazon synthétique",
                    true, true, true,
                    "+21671912212",
                    "+21629325000",
                    "https://facebook.com/leclubdegammarth",
                    "https://instagram.com/leclubdegammarth",
                    36.92, 10.29,
                    4.9f,
                    "https://images.unsplash.com/photo-1612872087720-bb876e2e67d1?w=800",
                    "Club premium en bord de mer dans la zone touristique de Cap Gammarth. Plus de 6000 m² avec padel, football 5v5, squash, fitness, piscine et restaurant. Coaching privé et programmes enfants."
            ));
        });
        executor.shutdown();
    }
}
