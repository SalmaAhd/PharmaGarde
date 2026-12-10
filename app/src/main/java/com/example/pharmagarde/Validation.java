/*
 * Projet : PharmaGarde / MediTrack
 * Fichier : Validation.java
 * Description : Regles de validation des saisies (email, mot de passe, nom, telephone,
 *               quantite, date et heure). Classe Java pure : testable sans l'emulateur.
 * Responsable(s) :
 * - Ait Ahmiddouch Salma
 * - El Fatimi Hind
 * - Hibti Yassmine
 */
package com.example.pharmagarde;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Pattern;

public final class Validation {

    public static final int QUANTITE_MAX = 20;
    public static final int MOT_DE_PASSE_MIN = 6;

    private static final Pattern EMAIL = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");
    private static final Pattern NOM = Pattern.compile("^[\\p{L}][\\p{L} '\\-]{1,49}$");
    private static final Pattern TELEPHONE = Pattern.compile("^(\\+212|0)[5-7][0-9]{8}$");

    private Validation() { }

    /** Email : format nom@domaine.ext, 100 caracteres au maximum. */
    public static boolean emailValide(String email) {
        return email != null && email.length() <= 100 && EMAIL.matcher(email.trim()).matches();
    }

    /** Mot de passe : 6 caracteres minimum, au moins une lettre et un chiffre. */
    public static boolean motDePasseValide(String motDePasse) {
        if (motDePasse == null || motDePasse.length() < MOT_DE_PASSE_MIN) return false;
        boolean lettre = false;
        boolean chiffre = false;
        for (char c : motDePasse.toCharArray()) {
            if (Character.isLetter(c)) lettre = true;
            if (Character.isDigit(c)) chiffre = true;
        }
        return lettre && chiffre;
    }

    /** Nom : 2 a 50 caracteres, lettres, espaces, apostrophes et tirets uniquement. */
    public static boolean nomValide(String nom) {
        return nom != null && NOM.matcher(nom.trim()).matches();
    }

    /** Telephone (facultatif) : format marocain 0612345678 ou +212612345678. */
    public static boolean telephoneValide(String telephone) {
        if (telephone == null) return true;
        String t = telephone.replaceAll("[ .\\-]", "");
        return t.isEmpty() || TELEPHONE.matcher(t).matches();
    }

    /** Quantite : entier entre 1 et QUANTITE_MAX. Retourne 0 si la saisie est invalide. */
    public static int quantite(String texte) {
        if (texte == null) return 0;
        try {
            int q = Integer.parseInt(texte.trim());
            return (q >= 1 && q <= QUANTITE_MAX) ? q : 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** Vrai si la date (jj/MM/aaaa) et l'heure (HH:mm) ne sont pas dans le passe. */
    public static boolean dateHeureFuture(String date, String heure, long maintenantMs) {
        if (date == null || heure == null) return false;
        SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE);
        format.setLenient(false);
        try {
            Date d = format.parse(date + " " + heure);
            return d != null && d.getTime() >= maintenantMs - 60_000L;
        } catch (ParseException e) {
            return false;
        }
    }
}
