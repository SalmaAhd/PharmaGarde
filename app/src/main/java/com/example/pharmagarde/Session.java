/*
 * Projet : PharmaGarde / MediTrack
 * Fichier : Session.java
 * Description : Etat de la session (utilisateur connecte, ville par defaut) et liste des villes
 * Responsable(s) :
 * - Ait Ahmiddouch Salma
 * - El Fatimi Hind
 * - Hibti Yassmine
 */
package com.example.pharmagarde;

public class Session {

    public static final String[] VILLES = {"Casablanca", "Rabat", "Marrakech", "Tanger"};

    public static String currentEmail = "";
    public static String currentVilleDefaut = "Casablanca";

    public static int indexVille(String ville) {
        for (int i = 0; i < VILLES.length; i++) {
            if (VILLES[i].equals(ville)) return i;
        }
        return 0;
    }
}
