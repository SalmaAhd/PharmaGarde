/*
 * Projet : PharmaGarde / MediTrack
 * Fichier : FakeData.java
 * Description : Donnees fictives en memoire (pharmacies, medicaments, reservations, utilisateurs)
 * Responsable(s) :
 * - Ait Ahmiddouch Salma
 * - El Fatimi Hind
 * - Hibti Yassmine
 */
package com.example.pharmagarde;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Toutes les donnees de ce TP sont fictives et initialisees dans le code Java.
 * La base de donnees sera integree dans une prochaine etape du projet.
 */
public class FakeData {

    public static final String[] VILLES = {"Casablanca", "Rabat", "Marrakech", "Tanger"};

    public static final ArrayList<Pharmacie> PHARMACIES = new ArrayList<>();
    public static final ArrayList<Medicament> MEDICAMENTS = new ArrayList<>();
    public static final ArrayList<Reservation> RESERVATIONS = new ArrayList<>();

    /** email -> {motDePasse, nom, telephone, villeParDefaut} */
    public static final HashMap<String, String[]> USERS = new HashMap<>();

    public static String currentEmail = "";
    public static String currentVilleDefaut = "Casablanca";

    static {
        // ----- Pharmacies -----
        PHARMACIES.add(new Pharmacie("Pharmacie Al Amal", "12 Bd Zerktouni", "0522 00 00 01", "Casablanca", "20h00 - 08h00", 1.2, 0));
        PHARMACIES.add(new Pharmacie("Pharmacie Ibn Sina", "45 Rue Ghandi", "0522 00 00 02", "Casablanca", "20h00 - 08h00", 2.8, 1));
        PHARMACIES.add(new Pharmacie("Pharmacie Centrale", "3 Av. Hassan II", "0522 00 00 03", "Casablanca", "24h/24", 3.5, 2));

        PHARMACIES.add(new Pharmacie("Pharmacie Agdal", "8 Rue Oued Ziz", "0537 00 00 01", "Rabat", "20h00 - 08h00", 0.9, 0));
        PHARMACIES.add(new Pharmacie("Pharmacie Hassan", "21 Av. Allal Ben Abdellah", "0537 00 00 02", "Rabat", "20h00 - 08h00", 2.1, 1));
        PHARMACIES.add(new Pharmacie("Pharmacie Les Orangers", "5 Av. de France", "0537 00 00 03", "Rabat", "24h/24", 4.0, 2));

        PHARMACIES.add(new Pharmacie("Pharmacie Menara", "17 Av. Mohammed VI", "0524 00 00 01", "Marrakech", "20h00 - 08h00", 1.5, 0));
        PHARMACIES.add(new Pharmacie("Pharmacie Gueliz", "30 Rue de Yougoslavie", "0524 00 00 02", "Marrakech", "20h00 - 08h00", 2.4, 1));
        PHARMACIES.add(new Pharmacie("Pharmacie Koutoubia", "2 Place de la Koutoubia", "0524 00 00 03", "Marrakech", "24h/24", 3.9, 2));

        PHARMACIES.add(new Pharmacie("Pharmacie Detroit", "9 Bd Pasteur", "0539 00 00 01", "Tanger", "20h00 - 08h00", 1.1, 0));
        PHARMACIES.add(new Pharmacie("Pharmacie Iberia", "14 Rue de Fes", "0539 00 00 02", "Tanger", "20h00 - 08h00", 2.6, 1));
        PHARMACIES.add(new Pharmacie("Pharmacie Marchan", "6 Av. des FAR", "0539 00 00 03", "Tanger", "24h/24", 3.3, 2));

        // ----- Medicaments -----
        MEDICAMENTS.add(new Medicament("Doliprane 1000 mg", "Antidouleur", true));
        MEDICAMENTS.add(new Medicament("Ibuprofene 400 mg", "Anti-inflammatoire", true));
        MEDICAMENTS.add(new Medicament("Amoxicilline 500 mg", "Antibiotique", true));
        MEDICAMENTS.add(new Medicament("Augmentin 1 g", "Antibiotique", false));
        MEDICAMENTS.add(new Medicament("Spasfon", "Antispasmodique", true));
        MEDICAMENTS.add(new Medicament("Smecta", "Digestif", true));
        MEDICAMENTS.add(new Medicament("Ventoline", "Respiratoire", false));
        MEDICAMENTS.add(new Medicament("Vitamine C 500 mg", "Vitamine", true));

        // ----- Utilisateur de demonstration -----
        USERS.put("demo@pharmagarde.ma", new String[]{"1234", "Utilisateur Demo", "0600 00 00 00", "Casablanca"});

        // ----- Une reservation de depart -----
        RESERVATIONS.add(new Reservation("Pharmacie Al Amal", "Doliprane 1000 mg", 2,
                "25/11/2026", "10:30", "Retrait en pharmacie", Reservation.CONFIRMEE));
    }

    public static String nomUtilisateur(String email) {
        String[] u = USERS.get(email);
        return (u != null) ? u[1] : "";
    }

    public static int indexVille(String ville) {
        for (int i = 0; i < VILLES.length; i++) {
            if (VILLES[i].equals(ville)) return i;
        }
        return 0;
    }
}
