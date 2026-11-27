/*
 * Projet : PharmaGarde / MediTrack
 * Fichier : PharmacieDetailActivity.java
 * Description : Details d'une pharmacie selectionnee (donnees recues par Intent)
 * Responsable(s) :
 * - Ait Ahmiddouch Salma
 * - El Fatimi Hind
 * - Hibti Yassmine
 */
package com.example.pharmagarde;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class PharmacieDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pharmacie_detail);
        Outils.configurerToolbar(this, R.string.detail_title, true);

        // Donnees recues de la liste (getStringExtra)
        final String nom = getIntent().getStringExtra("nom");
        String adresse = getIntent().getStringExtra("adresse");
        String telephone = getIntent().getStringExtra("telephone");
        String horaires = getIntent().getStringExtra("horaires");
        String distance = getIntent().getStringExtra("distance");

        ((TextView) findViewById(R.id.tvNom)).setText(nom);
        ((TextView) findViewById(R.id.tvAdresse)).setText(adresse);
        ((TextView) findViewById(R.id.tvTelephone)).setText(telephone);
        ((TextView) findViewById(R.id.tvHoraires)).setText(horaires);
        ((TextView) findViewById(R.id.tvDistance)).setText(getString(R.string.detail_distance_value, distance));

        Button btnReserve = findViewById(R.id.btnReserve);
        Button btnBack = findViewById(R.id.btnBack);

        btnReserve.setOnClickListener(v -> {
            Intent intent = new Intent(PharmacieDetailActivity.this, ReservationActivity.class);
            intent.putExtra("pharmacie", nom);
            startActivity(intent);
        });

        btnBack.setOnClickListener(v -> finish());
    }
}
