/*
 * Projet : PharmaGarde / MediTrack
 * Fichier : Pharmacie.java
 * Description : Classe modele : une pharmacie (donnees fictives)
 * Responsable(s) :
 * - Ait Ahmiddouch Salma
 * - El Fatimi Hind
 * - Hibti Yassmine
 */
package com.example.pharmagarde;

public class Pharmacie {
    public final String nom;
    public final String adresse;
    public final String telephone;
    public final String ville;
    public final String horaires;
    public final double distanceKm;
    /** 0 ou 1 : de garde un jour sur deux ; 2 : garde permanente (24h/24). */
    public final int groupe;

    public Pharmacie(String nom, String adresse, String telephone, String ville,
                     String horaires, double distanceKm, int groupe) {
        this.nom = nom;
        this.adresse = adresse;
        this.telephone = telephone;
        this.ville = ville;
        this.horaires = horaires;
        this.distanceKm = distanceKm;
        this.groupe = groupe;
    }
}
