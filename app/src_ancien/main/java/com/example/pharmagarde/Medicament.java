/*
 * Projet : PharmaGarde / MediTrack
 * Fichier : Medicament.java
 * Description : Classe modele : un medicament (donnees fictives)
 * Responsable(s) :
 * - Ait Ahmiddouch Salma
 * - El Fatimi Hind
 * - Hibti Yassmine
 */
package com.example.pharmagarde;

public class Medicament {
    public final String nom;
    public final String categorie;
    public final boolean disponible;

    public Medicament(String nom, String categorie, boolean disponible) {
        this.nom = nom;
        this.categorie = categorie;
        this.disponible = disponible;
    }
}
