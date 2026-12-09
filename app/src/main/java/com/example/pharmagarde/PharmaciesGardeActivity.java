/*
 * Projet : PharmaGarde / MediTrack
 * Fichier : PharmaciesGardeActivity.java
 * Description : Liste des pharmacies de garde (ListView), chargee depuis l'API dans un thread secondaire avec ProgressBar
 * Responsable(s) :
 * - Ait Ahmiddouch Salma
 * - El Fatimi Hind
 * - Hibti Yassmine
 */
package com.example.pharmagarde;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pharmacies_garde);
        Outils.configurerToolbar(this, R.string.pharm_title, true);
        db = new DatabaseHelper(this);

        // Ville recue depuis l'accueil (getStringExtra)
        ville = getIntent().getStringExtra("ville");
        if (ville == null) {
            ville = Session.currentVilleDefaut;
        }

        TextView tvVille = findViewById(R.id.tvVille);
        tvVille.setText(getString(R.string.pharm_city, ville));
        tvDate = findViewById(R.id.tvDate);
        Button btnDate = findViewById(R.id.btnPickDate);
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

    /** Recalcule la liste selon la ville et la date, puis actualise l'affichage. */
    private void mettreAJourListe() {
        pharmaciesAffichees.clear();
        items.clear();

        int groupeDuJour = calendrier.get(Calendar.DAY_OF_YEAR) % 2;
        for (Pharmacie p : db.getPharmacies(ville)) {
            boolean memeVille = p.ville.equals(ville);
            boolean deGarde = (p.groupe == 2) || (p.groupe == groupeDuJour);
            if (memeVille && deGarde) {
                pharmaciesAffichees.add(p);
                items.add(getString(R.string.pharm_item, p.nom, p.adresse,
                        String.valueOf(p.distanceKm)));
            }
        }
        adapter.notifyDataSetChanged();

        SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE);
        tvDate.setText(getString(R.string.pharm_date, format.format(calendrier.getTime())));
    }
}
