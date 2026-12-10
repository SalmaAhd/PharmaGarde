/*
 * Projet : PharmaGarde / MediTrack
 * Fichier : Outils.java
 * Description : Methodes utilitaires partagees (Toolbar et deconnexion)
 * Responsable(s) :
 * - Ait Ahmiddouch Salma
 * - El Fatimi Hind
 * - Hibti Yassmine
 */
        package com.example.pharmagarde;

import android.app.Activity;
import android.content.Intent;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class Outils {

    /** Configure la Toolbar de l'ecran : titre et, si besoin, fleche de retour. */
    public static void configurerToolbar(AppCompatActivity activity, int titreRes, boolean retour) {
        Toolbar toolbar = activity.findViewById(R.id.toolbar);
        activity.setSupportActionBar(toolbar);
        if (activity.getSupportActionBar() != null) {
            activity.getSupportActionBar().setTitle(titreRes);
            activity.getSupportActionBar().setDisplayHomeAsUpEnabled(retour);
        }
        if (retour) {
            toolbar.setNavigationOnClickListener(v -> activity.finish());
        }
    }

    /** Affiche une AlertDialog de confirmation puis retourne a l'ecran de connexion. */
    public static void confirmerDeconnexion(Activity activity) {
        new AlertDialog.Builder(activity)
                .setTitle(R.string.logout_title)
                .setMessage(R.string.logout_msg)
                .setPositiveButton(R.string.btn_yes, (dialog, which) -> {
                    Session.currentEmail = "";
                    Intent intent = new Intent(activity, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    activity.startActivity(intent);
                })
                .setNegativeButton(R.string.btn_no, null)
                .show();
    }
}