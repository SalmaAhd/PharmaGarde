/*
 * Projet : PharmaGarde / MediTrack
 * Fichier : LocalisationHelper.java
 * Description : API native de geolocalisation (LocationManager) : permission, position actuelle, delai maximum
 * Responsable(s) :
 * - Ait Ahmiddouch Salma
 * - El Fatimi Hind
 * - Hibti Yassmine
 */
package com.example.pharmagarde;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.core.content.ContextCompat;

import java.util.ArrayList;

public class LocalisationHelper {

    public interface Callback {
        void onPosition(double latitude, double longitude);

        void onErreur(String message);
    }

    /** Delai maximum d'attente d'une position (ms). */
    private static final long DELAI_MS = 15000;

    private final Context context;
    private final LocationManager manager;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private LocationListener ecouteur;
    private Runnable delaiDepasse;
    private boolean termine = true;

    public LocalisationHelper(Context context) {
        this.context = context;
        this.manager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
    }

    /** Vrai si l'utilisateur a accepte la localisation precise ou approximative. */
    public static boolean permissionAccordee(Context context) {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    /** Demande une position fraiche. Le resultat arrive sur le thread principal. */
    @SuppressLint("MissingPermission")
    public void demander(Callback callback) {
        annuler();

        if (!permissionAccordee(context)) {
            callback.onErreur(context.getString(R.string.loc_permission_denied));
            return;
        }
        if (manager == null) {
            callback.onErreur(context.getString(R.string.loc_disabled));
            return;
        }

        final ArrayList<String> fournisseurs = new ArrayList<>();
        for (String f : new String[]{LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER}) {
            try {
                if (manager.isProviderEnabled(f)) fournisseurs.add(f);
            } catch (Exception ignore) {
                // fournisseur indisponible
            }
        }
        if (fournisseurs.isEmpty()) {
            callback.onErreur(context.getString(R.string.loc_disabled));
            return;
        }

        termine = false;
        ecouteur = new LocationListener() {
            @Override
            public void onLocationChanged(Location location) {
                if (termine) return;
                arreter();
                callback.onPosition(location.getLatitude(), location.getLongitude());
            }

            @Override
            public void onStatusChanged(String provider, int status, Bundle extras) {
            }

            @Override
            public void onProviderEnabled(String provider) {
            }

            @Override
            public void onProviderDisabled(String provider) {
            }
        };

        boolean demandeEnvoyee = false;
        for (String f : fournisseurs) {
            try {
                manager.requestLocationUpdates(f, 0L, 0f, ecouteur, Looper.getMainLooper());
                demandeEnvoyee = true;
            } catch (SecurityException | IllegalArgumentException ignore) {
                // ex. localisation precise refusee : on essaie l'autre fournisseur
            }
        }
        if (!demandeEnvoyee) {
            arreter();
            callback.onErreur(context.getString(R.string.loc_permission_denied));
            return;
        }

        delaiDepasse = () -> {
            if (termine) return;
            Location derniere = derniereConnue(fournisseurs);
            arreter();
            if (derniere != null) {
                callback.onPosition(derniere.getLatitude(), derniere.getLongitude());
            } else {
                callback.onErreur(context.getString(R.string.loc_timeout));
            }
        };
        handler.postDelayed(delaiDepasse, DELAI_MS);
    }

    /** A appeler quand l'ecran se ferme : arrete toute recherche en cours. */
    public void annuler() {
        arreter();
    }

    @SuppressLint("MissingPermission")
    private Location derniereConnue(ArrayList<String> fournisseurs) {
        Location meilleure = null;
        for (String f : fournisseurs) {
            try {
                Location l = manager.getLastKnownLocation(f);
                if (l != null && (meilleure == null || l.getTime() > meilleure.getTime())) {
                    meilleure = l;
                }
            } catch (SecurityException ignore) {
                // permission insuffisante pour ce fournisseur
            }
        }
        return meilleure;
    }

    private void arreter() {
        termine = true;
        if (delaiDepasse != null) {
            handler.removeCallbacks(delaiDepasse);
            delaiDepasse = null;
        }
        if (ecouteur != null && manager != null) {
            manager.removeUpdates(ecouteur);
            ecouteur = null;
        }
    }
}
