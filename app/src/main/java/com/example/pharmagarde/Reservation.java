/*
 * Projet : PharmaGarde / MediTrack
 * Fichier : Reservation.java
 * Description : Classe modele : une reservation de medicament
 * Responsable(s) :
 * - Ait Ahmiddouch Salma
 * - El Fatimi Hind
 * - Hibti Yassmine
 */
package com.example.pharmagarde;

public class Reservation {
    public static final int EN_ATTENTE = 0;
    public static final int CONFIRMEE = 1;

    public final String pharmacie;
    public final String medicament;
    public final int quantite;
    public final String date;
    public final String heure;
    public final String mode;
    public final int statut;

    public Reservation(String pharmacie, String medicament, int quantite,
                       String date, String heure, String mode, int statut) {
        this.pharmacie = pharmacie;
        this.medicament = medicament;
        this.quantite = quantite;
        this.date = date;
        this.heure = heure;
        this.mode = mode;
        this.statut = statut;
    }
}
