/*
 * Projet : PharmaGarde / MediTrack
 * Fichier : ApiClient.java
 * Description : Client REST : telecharge le JSON en ligne dans un thread secondaire,
 *               l'analyse (org.json), met a jour la base SQLite et gere les erreurs reseau
 * Responsable(s) :
 * - Ait Ahmiddouch Salma
 * - El Fatimi Hind
 * - Hibti Yassmine
 */
package com.example.pharmagarde;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ApiClient {

    /** Adresse du JSON publie sur GitHub. Pour changer de source (MockAPI...), modifier cette ligne. */
    public static final String URL_API =
            "https://raw.githubusercontent.com/SalmaAhd/PharmaGarde/main/api/pharmacies.json";

    /** Pause artificielle (en ms) pour montrer la ProgressBar a la soutenance. Laisser 0 en usage normal. */
    private static final int DELAI_DEMO_MS = 0;

    private static final int DELAI_CONNEXION_MS = 8000;

    /** Thread secondaire : un seul traitement reseau a la fois. */
    private static final ExecutorService EXECUTEUR = Executors.newSingleThreadExecutor();

    /** Handler du thread principal : le resultat revient toujours sur l'interface. */
    private static final Handler THREAD_UI = new Handler(Looper.getMainLooper());

    public interface Callback {
        void onSucces(int nbPharmacies, int nbMedicaments);

        void onErreur(String message);
    }

    /** Erreur HTTP (code different de 200). */
    private static class ErreurHttp extends IOException {
        final int code;

        ErreurHttp(int code) {
            super("HTTP " + code);
            this.code = code;
        }
    }

    /**
     * Telecharge les pharmacies et medicaments en ligne, remplace les donnees SQLite,
     * puis appelle le callback sur le thread principal.
     */
    public static void synchroniser(Context context, Callback callback) {
        final Context app = context.getApplicationContext();

        if (!reseauDisponible(app)) {
            callback.onErreur(app.getString(R.string.err_no_network));
            return;
        }

        EXECUTEUR.execute(() -> {
            try {
                if (DELAI_DEMO_MS > 0) {
                    Thread.sleep(DELAI_DEMO_MS);
                }
                String json = telecharger(URL_API);

                JSONObject racine = new JSONObject(json);
                ArrayList<Pharmacie> pharmacies = lirePharmacies(racine.getJSONArray("pharmacies"));
                ArrayList<Medicament> medicaments = lireMedicaments(racine.getJSONArray("medicaments"));

                DatabaseHelper db = new DatabaseHelper(app);
                db.remplacerPharmacies(pharmacies);
                db.remplacerMedicaments(medicaments);
                db.close();

                final int nbP = pharmacies.size();
                final int nbM = medicaments.size();
                THREAD_UI.post(() -> callback.onSucces(nbP, nbM));

            } catch (SocketTimeoutException e) {
                erreur(callback, app.getString(R.string.err_timeout));
            } catch (ErreurHttp e) {
                erreur(callback, app.getString(R.string.err_http, e.code));
            } catch (IOException e) {
                erreur(callback, app.getString(R.string.err_network));
            } catch (JSONException e) {
                erreur(callback, app.getString(R.string.err_json));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                erreur(callback, app.getString(R.string.err_network));
            }
        });
    }

    private static void erreur(Callback callback, String message) {
        THREAD_UI.post(() -> callback.onErreur(message));
    }

    /** Verifie qu'une connexion a internet est active (avant de lancer la requete). */
    public static boolean reseauDisponible(Context context) {
        ConnectivityManager cm =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        Network reseau = cm.getActiveNetwork();
        if (reseau == null) return false;
        NetworkCapabilities caps = cm.getNetworkCapabilities(reseau);
        return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    /** Requete GET : retourne le corps de la reponse sous forme de texte. */
    private static String telecharger(String adresse) throws IOException {
        HttpURLConnection connexion = null;
        try {
            connexion = (HttpURLConnection) new URL(adresse).openConnection();
            connexion.setRequestMethod("GET");
            connexion.setConnectTimeout(DELAI_CONNEXION_MS);
            connexion.setReadTimeout(DELAI_CONNEXION_MS);
            connexion.setRequestProperty("Accept", "application/json");

            int code = connexion.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                throw new ErreurHttp(code);
            }

            StringBuilder sb = new StringBuilder();
            try (BufferedReader lecteur = new BufferedReader(
                    new InputStreamReader(connexion.getInputStream(), StandardCharsets.UTF_8))) {
                String ligne;
                while ((ligne = lecteur.readLine()) != null) {
                    sb.append(ligne).append('\n');
                }
            }
            return sb.toString();
        } finally {
            if (connexion != null) connexion.disconnect();
        }
    }

    private static ArrayList<Pharmacie> lirePharmacies(JSONArray tableau) throws JSONException {
        if (tableau.length() == 0) throw new JSONException("liste de pharmacies vide");
        ArrayList<Pharmacie> liste = new ArrayList<>();
        for (int i = 0; i < tableau.length(); i++) {
            JSONObject o = tableau.getJSONObject(i);
            liste.add(new Pharmacie(
                    o.getString("nom"),
                    o.getString("adresse"),
                    o.getString("telephone"),
                    o.getString("ville"),
                    o.getString("horaires"),
                    o.getDouble("distance"),
                    o.getInt("groupe"),
                    o.optDouble("latitude", 0),
                    o.optDouble("longitude", 0)));
        }
        return liste;
    }

    private static ArrayList<Medicament> lireMedicaments(JSONArray tableau) throws JSONException {
        if (tableau.length() == 0) throw new JSONException("liste de medicaments vide");
        ArrayList<Medicament> liste = new ArrayList<>();
        for (int i = 0; i < tableau.length(); i++) {
            JSONObject o = tableau.getJSONObject(i);
            liste.add(new Medicament(
                    o.getString("nom"),
                    o.getString("categorie"),
                    o.getBoolean("disponible")));
        }
        return liste;
    }
}
