/*
 * Projet : PharmaGarde / MediTrack
 * Fichier : ConnexionReceiver.java
 * Description : BroadcastReceiver qui detecte la perte et le retour de la connexion internet
 *               (changement de reseau et mode avion). Enregistre dans le code de l'activite.
 * Responsable(s) :
 * - Ait Ahmiddouch Salma
 * - El Fatimi Hind
 * - Hibti Yassmine
 */
package com.example.pharmagarde;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;

import androidx.core.content.ContextCompat;

public class ConnexionReceiver extends BroadcastReceiver {

    /** Prevenu uniquement quand l'etat de la connexion change. */
    public interface Listener {
        void onChangement(boolean connecte);
    }

    private final Listener listener;
    private boolean dernierEtat;

    public ConnexionReceiver(Context context, Listener listener) {
        this.listener = listener;
        this.dernierEtat = ApiClient.reseauDisponible(context);
    }

    /** Enregistre le recepteur (a appeler dans onStart de l'activite). */
    @SuppressWarnings("deprecation")
    public void enregistrer(Context context) {
        dernierEtat = ApiClient.reseauDisponible(context);
        IntentFilter filtre = new IntentFilter();
        filtre.addAction(ConnectivityManager.CONNECTIVITY_ACTION);
        filtre.addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED);
        ContextCompat.registerReceiver(context, this, filtre, ContextCompat.RECEIVER_EXPORTED);
    }

    /** Desenregistre le recepteur (a appeler dans onStop de l'activite). */
    public void desenregistrer(Context context) {
        try {
            context.unregisterReceiver(this);
        } catch (IllegalArgumentException ignore) {
            // deja desenregistre
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null) return;

        boolean connecte;
        if (Intent.ACTION_AIRPLANE_MODE_CHANGED.equals(intent.getAction())) {
            // Mode avion active : plus de connexion. Desactive : on attend l'evenement reseau.
            if (!intent.getBooleanExtra("state", false)) return;
            connecte = false;
        } else {
            connecte = ApiClient.reseauDisponible(context);
        }

        if (connecte != dernierEtat) {
            dernierEtat = connecte;
            listener.onChangement(connecte);
        }
    }
}
