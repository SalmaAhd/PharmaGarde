/*
 * Projet : PharmaGarde / MediTrack
 * Fichier : PharmaciesGardeActivity.java
 * Description : Liste des pharmacies de garde (ListView) : chargement API en thread secondaire avec
 *               ProgressBar, tri par distance reelle (geolocalisation) et BroadcastReceiver
 *               de connexion (perte et retour d'internet)
 * Responsable(s) :
 * - Ait Ahmiddouch Salma
 * - El Fatimi Hind
 * - Hibti Yassmine
 */
package com.example.pharmagarde;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Locale;

public class PharmaciesGardeActivity extends AppCompatActivity {

    private String ville;
    private final Calendar calendrier = Calendar.getInstance();

    private final ArrayList<Pharmacie> pharmaciesAffichees = new ArrayList<>();
    private final ArrayList<String> items = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private TextView tvDate;
    private DatabaseHelper db;
    private View layoutChargement;
    private View layoutErreur;
    private TextView tvErreur;

    // BroadcastReceiver : perte et retour de la connexion
    private ConnexionReceiver connexionReceiver;

    // Geolocalisation
    private LocalisationHelper localisation;
    private TextView tvPosition;
    private boolean positionConnue = false;
    private double positionLat;
    private double positionLng;

    /** Fenetre systeme de demande de permission (Android 6+). */
    private final ActivityResultLauncher<String[]> demandePermission =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    resultat -> {
                        if (LocalisationHelper.permissionAccordee(this)) {
                            chercherPosition();
                        } else {
                            tvPosition.setText(R.string.loc_permission_denied);
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pharmacies_garde);
        Outils.configurerToolbar(this, R.string.pharm_title, true);
        db = new DatabaseHelper(this);
        localisation = new LocalisationHelper(this);

        // Recepteur de connexion (enregistre dans onStart, retire dans onStop)
        connexionReceiver = new ConnexionReceiver(this, connecte -> {
            if (isFinishing() || isDestroyed()) return;
            if (connecte) {
                Toast.makeText(this, R.string.conn_back, Toast.LENGTH_SHORT).show();
                chargerDepuisApi();
            } else {
                layoutChargement.setVisibility(View.GONE);
                tvErreur.setText(getString(R.string.conn_lost) + "\n" + getString(R.string.err_local_shown));
                layoutErreur.setVisibility(View.VISIBLE);
                Toast.makeText(this, R.string.conn_lost, Toast.LENGTH_SHORT).show();
            }
        });

        // Ville recue depuis l'accueil (getStringExtra)
        ville = getIntent().getStringExtra("ville");
        if (ville == null) {
            ville = Session.currentVilleDefaut;
        }

        TextView tvVille = findViewById(R.id.tvVille);
        tvVille.setText(getString(R.string.pharm_city, ville));
        tvDate = findViewById(R.id.tvDate);
        Button btnDate = findViewById(R.id.btnPickDate);
        Button btnLocate = findViewById(R.id.btnLocate);
        tvPosition = findViewById(R.id.tvPosition);
        ListView listView = findViewById(R.id.listPharmacies);

        adapter = new ArrayAdapter<>(this, R.layout.item_row, R.id.tvItem, items);
        listView.setAdapter(adapter);
        listView.setEmptyView(findViewById(R.id.tvEmpty));

        layoutChargement = findViewById(R.id.layoutChargement);
        layoutErreur = findViewById(R.id.layoutErreur);
        tvErreur = findViewById(R.id.tvErreur);
        findViewById(R.id.btnRetry).setOnClickListener(v -> chargerDepuisApi());

        // Affichage immediat des donnees locales, puis mise a jour depuis l'API
        mettreAJourListe();
        chargerDepuisApi();

        btnDate.setOnClickListener(v -> {
            DatePickerDialog dialog = new DatePickerDialog(this,
                    (view, year, month, dayOfMonth) -> {
                        calendrier.set(year, month, dayOfMonth);
                        mettreAJourListe();
                    },
                    calendrier.get(Calendar.YEAR),
                    calendrier.get(Calendar.MONTH),
                    calendrier.get(Calendar.DAY_OF_MONTH));
            dialog.show();
        });

        // Bouton de geolocalisation : permission d'abord, position ensuite
        btnLocate.setOnClickListener(v -> {
            if (LocalisationHelper.permissionAccordee(this)) {
                chercherPosition();
            } else {
                demandePermission.launch(new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION});
            }
        });

        // Selection d'un element : affichage de ses informations
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Pharmacie p = pharmaciesAffichees.get(position);
            Intent intent = new Intent(PharmaciesGardeActivity.this, PharmacieDetailActivity.class);
            intent.putExtra("nom", p.nom);
            intent.putExtra("adresse", p.adresse);
            intent.putExtra("telephone", p.telephone);
            intent.putExtra("horaires", p.horaires);
            intent.putExtra("distance", String.valueOf(p.distanceKm));
            startActivity(intent);
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        connexionReceiver.enregistrer(this);
    }

    @Override
    protected void onStop() {
        super.onStop();
        connexionReceiver.desenregistrer(this);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        localisation.annuler();
    }

    /** Cherche la position de l'utilisateur, puis retrie la liste par distance. */
    private void chercherPosition() {
        tvPosition.setText(R.string.loc_searching);
        localisation.demander(new LocalisationHelper.Callback() {
            @Override
            public void onPosition(double latitude, double longitude) {
                if (isFinishing() || isDestroyed()) return;
                positionConnue = true;
                positionLat = latitude;
                positionLng = longitude;
                tvPosition.setText(getString(R.string.loc_found, latitude, longitude));
                mettreAJourListe();
            }

            @Override
            public void onErreur(String message) {
                if (isFinishing() || isDestroyed()) return;
                tvPosition.setText(message);
            }
        });
    }

    /** Lance la synchronisation (thread secondaire) : ProgressBar pendant l'attente, message en cas d'erreur. */
    private void chargerDepuisApi() {
        layoutChargement.setVisibility(View.VISIBLE);
        layoutErreur.setVisibility(View.GONE);
        ApiClient.synchroniser(this, new ApiClient.Callback() {
            @Override
            public void onSucces(int nbPharmacies, int nbMedicaments) {
                if (isFinishing() || isDestroyed()) return;
                layoutChargement.setVisibility(View.GONE);
                mettreAJourListe();
            }

            @Override
            public void onErreur(String message) {
                if (isFinishing() || isDestroyed()) return;
                layoutChargement.setVisibility(View.GONE);
                tvErreur.setText(message + "\n" + getString(R.string.err_local_shown));
                layoutErreur.setVisibility(View.VISIBLE);
            }
        });
    }

    /** Distance reelle entre l'utilisateur et la pharmacie (si les deux positions sont connues). */
    private Pharmacie avecDistanceReelle(Pharmacie p) {
        if (!positionConnue || (p.latitude == 0 && p.longitude == 0)) {
            return p;
        }
        float[] resultat = new float[1];
        Location.distanceBetween(positionLat, positionLng, p.latitude, p.longitude, resultat);
        double km = Math.round(resultat[0] / 100.0) / 10.0;
        return new Pharmacie(p.nom, p.adresse, p.telephone, p.ville, p.horaires,
                km, p.groupe, p.latitude, p.longitude);
    }

    /** Recalcule la liste selon la ville, la date et la position, puis actualise l'affichage. */
    private void mettreAJourListe() {
        ArrayList<Pharmacie> candidates = new ArrayList<>();

        int groupeDuJour = calendrier.get(Calendar.DAY_OF_YEAR) % 2;
        for (Pharmacie p : db.getPharmacies(ville)) {
            boolean memeVille = p.ville.equals(ville);
            boolean deGarde = (p.groupe == 2) || (p.groupe == groupeDuJour);
            if (memeVille && deGarde) {
                candidates.add(avecDistanceReelle(p));
            }
        }
        if (positionConnue) {
            candidates.sort(Comparator.comparingDouble(p -> p.distanceKm));
        }

        pharmaciesAffichees.clear();
        items.clear();
        for (Pharmacie p : candidates) {
            pharmaciesAffichees.add(p);
            items.add(getString(R.string.pharm_item, p.nom, p.adresse, String.valueOf(p.distanceKm)));
        }
        adapter.notifyDataSetChanged();

        SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE);
        tvDate.setText(getString(R.string.pharm_date, format.format(calendrier.getTime())));
    }
}
