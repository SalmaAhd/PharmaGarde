/*
 * Projet : PharmaGarde / MediTrack
 * Fichier : DatabaseHelper.java
 * Description : Base de donnees SQLite : creation des tables, donnees initiales et operations CRUD
 * Responsable(s) :
 * - Ait Ahmiddouch Salma
 * - El Fatimi Hind
 * - Hibti Yassmine
 */
package com.example.pharmagarde;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

/**
 * Base SQLite de l'application. Les donnees restent apres la fermeture de l'application.
 * Tables : users, pharmacies, medicaments, reservations.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "pharmagarde.db";
    private static final int DB_VERSION = 2;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // =========================== Creation ===========================

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (email TEXT PRIMARY KEY, password TEXT NOT NULL, "
                + "nom TEXT NOT NULL, telephone TEXT, ville TEXT)");
        db.execSQL("CREATE TABLE pharmacies (id INTEGER PRIMARY KEY AUTOINCREMENT, nom TEXT, "
                + "adresse TEXT, telephone TEXT, ville TEXT, horaires TEXT, distance REAL, groupe INTEGER, "
                + "latitude REAL, longitude REAL)");
        db.execSQL("CREATE TABLE medicaments (id INTEGER PRIMARY KEY AUTOINCREMENT, nom TEXT, "
                + "categorie TEXT, disponible INTEGER)");
        db.execSQL("CREATE TABLE reservations (id INTEGER PRIMARY KEY AUTOINCREMENT, email TEXT, "
                + "pharmacie TEXT, medicament TEXT, quantite INTEGER, date TEXT, heure TEXT, "
                + "mode TEXT, statut INTEGER)");
        remplirDonneesInitiales(db);
    }

    /** Version 2 : ajout des coordonnees GPS des pharmacies, sans perdre les utilisateurs ni les reservations. */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE pharmacies ADD COLUMN latitude REAL");
            db.execSQL("ALTER TABLE pharmacies ADD COLUMN longitude REAL");
        }
    }

    private void remplirDonneesInitiales(SQLiteDatabase db) {
        ajouterPharmacie(db, "Pharmacie Al Amal", "12 Bd Zerktouni", "0522 00 00 01", "Casablanca", "20h00 - 08h00", 1.2, 0, 33.589, -7.63);
        ajouterPharmacie(db, "Pharmacie Ibn Sina", "45 Rue Ghandi", "0522 00 00 02", "Casablanca", "20h00 - 08h00", 2.8, 1, 33.565, -7.61);
        ajouterPharmacie(db, "Pharmacie Centrale", "3 Av. Hassan II", "0522 00 00 03", "Casablanca", "24h/24", 3.5, 2, 33.5731, -7.5898);

        ajouterPharmacie(db, "Pharmacie Agdal", "8 Rue Oued Ziz", "0537 00 00 01", "Rabat", "20h00 - 08h00", 0.9, 0, 33.99, -6.85);
        ajouterPharmacie(db, "Pharmacie Hassan", "21 Av. Allal Ben Abdellah", "0537 00 00 02", "Rabat", "20h00 - 08h00", 2.1, 1, 34.0209, -6.8416);
        ajouterPharmacie(db, "Pharmacie Les Orangers", "5 Av. de France", "0537 00 00 03", "Rabat", "24h/24", 4.0, 2, 34.0, -6.83);

        ajouterPharmacie(db, "Pharmacie Menara", "17 Av. Mohammed VI", "0524 00 00 01", "Marrakech", "20h00 - 08h00", 1.5, 0, 31.62, -8.02);
        ajouterPharmacie(db, "Pharmacie Gueliz", "30 Rue de Yougoslavie", "0524 00 00 02", "Marrakech", "20h00 - 08h00", 2.4, 1, 31.635, -8.01);
        ajouterPharmacie(db, "Pharmacie Koutoubia", "2 Place de la Koutoubia", "0524 00 00 03", "Marrakech", "24h/24", 3.9, 2, 31.6295, -7.9811);

        ajouterPharmacie(db, "Pharmacie Detroit", "9 Bd Pasteur", "0539 00 00 01", "Tanger", "20h00 - 08h00", 1.1, 0, 35.77, -5.81);
        ajouterPharmacie(db, "Pharmacie Iberia", "14 Rue de Fes", "0539 00 00 02", "Tanger", "20h00 - 08h00", 2.6, 1, 35.7595, -5.834);
        ajouterPharmacie(db, "Pharmacie Marchan", "6 Av. des FAR", "0539 00 00 03", "Tanger", "24h/24", 3.3, 2, 35.78, -5.82);

        ajouterMedicament(db, "Doliprane 1000 mg", "Antidouleur", true);
        ajouterMedicament(db, "Ibuprofene 400 mg", "Anti-inflammatoire", true);
        ajouterMedicament(db, "Amoxicilline 500 mg", "Antibiotique", true);
        ajouterMedicament(db, "Augmentin 1 g", "Antibiotique", false);
        ajouterMedicament(db, "Spasfon", "Antispasmodique", true);
        ajouterMedicament(db, "Smecta", "Digestif", true);
        ajouterMedicament(db, "Ventoline", "Respiratoire", false);
        ajouterMedicament(db, "Vitamine C 500 mg", "Vitamine", true);

        // Compte de demonstration : demo@pharmagarde.ma / 1234
        ContentValues u = new ContentValues();
        u.put("email", "demo@pharmagarde.ma");
        u.put("password", hasher("1234"));
        u.put("nom", "Utilisateur Demo");
        u.put("telephone", "0600 00 00 00");
        u.put("ville", "Casablanca");
        db.insert("users", null, u);
    }

    private void ajouterPharmacie(SQLiteDatabase db, String nom, String adresse, String tel,
                                  String ville, String horaires, double distance, int groupe,
                                  double latitude, double longitude) {
        ContentValues v = new ContentValues();
        v.put("nom", nom);
        v.put("adresse", adresse);
        v.put("telephone", tel);
        v.put("ville", ville);
        v.put("horaires", horaires);
        v.put("distance", distance);
        v.put("groupe", groupe);
        v.put("latitude", latitude);
        v.put("longitude", longitude);
        db.insert("pharmacies", null, v);
    }

    private void ajouterMedicament(SQLiteDatabase db, String nom, String categorie, boolean dispo) {
        ContentValues v = new ContentValues();
        v.put("nom", nom);
        v.put("categorie", categorie);
        v.put("disponible", dispo ? 1 : 0);
        db.insert("medicaments", null, v);
    }

    // =========================== Securite ===========================

    /** Les mots de passe ne sont jamais stockes en clair : on enregistre leur empreinte SHA-256. */
    public static String hasher(String texte) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] octets = md.digest(texte.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : octets) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    // =========================== Utilisateurs ===========================

    /** Retourne {nom, telephone, ville} si l'email et le mot de passe sont corrects, sinon null. */
    public String[] verifierConnexion(String email, String motDePasse) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT nom, telephone, ville FROM users WHERE email = ? AND password = ?",
                new String[]{email, hasher(motDePasse)});
        String[] resultat = null;
        if (c.moveToFirst()) {
            resultat = new String[]{c.getString(0), c.getString(1), c.getString(2)};
        }
        c.close();
        return resultat;
    }

    public boolean emailExiste(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT email FROM users WHERE email = ?", new String[]{email});
        boolean existe = c.moveToFirst();
        c.close();
        return existe;
    }

    public void ajouterUtilisateur(String email, String motDePasse, String nom, String telephone, String ville) {
        ContentValues v = new ContentValues();
        v.put("email", email);
        v.put("password", hasher(motDePasse));
        v.put("nom", nom);
        v.put("telephone", telephone);
        v.put("ville", ville);
        getWritableDatabase().insert("users", null, v);
    }

    /** Retourne {nom, telephone, ville} ou null si l'utilisateur n'existe pas. */
    public String[] getUtilisateur(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT nom, telephone, ville FROM users WHERE email = ?", new String[]{email});
        String[] resultat = null;
        if (c.moveToFirst()) {
            resultat = new String[]{c.getString(0), c.getString(1), c.getString(2)};
        }
        c.close();
        return resultat;
    }

    public void modifierUtilisateur(String email, String nom, String telephone, String ville) {
        ContentValues v = new ContentValues();
        v.put("nom", nom);
        v.put("telephone", telephone);
        v.put("ville", ville);
        getWritableDatabase().update("users", v, "email = ?", new String[]{email});
    }

    // =========================== Pharmacies et medicaments ===========================

    /** Liste des pharmacies d'une ville (ou de toutes les villes si ville == null). */
    public ArrayList<Pharmacie> getPharmacies(String ville) {
        ArrayList<Pharmacie> liste = new ArrayList<>();
        String sql = "SELECT nom, adresse, telephone, ville, horaires, distance, groupe, latitude, longitude FROM pharmacies";
        String[] args = null;
        if (ville != null) {
            sql += " WHERE ville = ?";
            args = new String[]{ville};
        }
        sql += " ORDER BY distance";
        Cursor c = getReadableDatabase().rawQuery(sql, args);
        while (c.moveToNext()) {
            liste.add(new Pharmacie(c.getString(0), c.getString(1), c.getString(2), c.getString(3),
                    c.getString(4), c.getDouble(5), c.getInt(6), c.getDouble(7), c.getDouble(8)));
        }
        c.close();
        return liste;
    }

    public ArrayList<Medicament> getMedicaments() {
        ArrayList<Medicament> liste = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT nom, categorie, disponible FROM medicaments ORDER BY nom", null);
        while (c.moveToNext()) {
            liste.add(new Medicament(c.getString(0), c.getString(1), c.getInt(2) == 1));
        }
        c.close();
        return liste;
    }

    /** Synchronisation API : remplace toutes les pharmacies par celles recues du serveur. */
    public void remplacerPharmacies(ArrayList<Pharmacie> liste) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete("pharmacies", null, null);
            for (Pharmacie p : liste) {
                ajouterPharmacie(db, p.nom, p.adresse, p.telephone, p.ville, p.horaires,
                        p.distanceKm, p.groupe, p.latitude, p.longitude);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    /** Synchronisation API : remplace tous les medicaments par ceux recus du serveur. */
    public void remplacerMedicaments(ArrayList<Medicament> liste) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete("medicaments", null, null);
            for (Medicament m : liste) {
                ajouterMedicament(db, m.nom, m.categorie, m.disponible);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    // =========================== Reservations (CRUD) ===========================

    /** CREATE : ajoute une reservation pour un utilisateur. */
    public long ajouterReservation(String email, Reservation r) {
        ContentValues v = new ContentValues();
        v.put("email", email);
        v.put("pharmacie", r.pharmacie);
        v.put("medicament", r.medicament);
        v.put("quantite", r.quantite);
        v.put("date", r.date);
        v.put("heure", r.heure);
        v.put("mode", r.mode);
        v.put("statut", r.statut);
        return getWritableDatabase().insert("reservations", null, v);
    }

    /** READ : toutes les reservations d'un utilisateur (la plus recente en premier). */
    public ArrayList<Reservation> getReservations(String email) {
        ArrayList<Reservation> liste = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, pharmacie, medicament, quantite, date, heure, mode, statut "
                        + "FROM reservations WHERE email = ? ORDER BY id DESC", new String[]{email});
        while (c.moveToNext()) {
            liste.add(lireReservation(c));
        }
        c.close();
        return liste;
    }

    /** READ : une reservation par son identifiant (null si elle n'existe pas). */
    public Reservation getReservation(int id) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, pharmacie, medicament, quantite, date, heure, mode, statut "
                        + "FROM reservations WHERE id = ?", new String[]{String.valueOf(id)});
        Reservation r = null;
        if (c.moveToFirst()) {
            r = lireReservation(c);
        }
        c.close();
        return r;
    }

    /** UPDATE : modifie une reservation existante. */
    public int modifierReservation(int id, String pharmacie, String medicament, int quantite,
                                   String date, String heure, String mode) {
        ContentValues v = new ContentValues();
        v.put("pharmacie", pharmacie);
        v.put("medicament", medicament);
        v.put("quantite", quantite);
        v.put("date", date);
        v.put("heure", heure);
        v.put("mode", mode);
        return getWritableDatabase().update("reservations", v, "id = ?", new String[]{String.valueOf(id)});
    }

    /** DELETE : supprime une reservation. */
    public int supprimerReservation(int id) {
        return getWritableDatabase().delete("reservations", "id = ?", new String[]{String.valueOf(id)});
    }

    private Reservation lireReservation(Cursor c) {
        return new Reservation(c.getInt(0), c.getString(1), c.getString(2), c.getInt(3),
                c.getString(4), c.getString(5), c.getString(6), c.getInt(7));
    }
}
