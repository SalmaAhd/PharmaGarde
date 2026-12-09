/*
 * Projet : PharmaGarde / MediTrack
 * Fichier : PharmacieDetailActivity.java
 * Description : Details d'une pharmacie selectionnee (donnees recues par Intent) et
 *               appel de la pharmacie par Intent implicite (ACTION_DIAL)
 * Responsable(s) :
 * - Ait Ahmiddouch Salma
 * - El Fatimi Hind
 * - Hibti Yassmine
 */
package com.example.pharmagarde;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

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
        final String telephone = getIntent().getStringExtra("telephone");
        String horaires = getIntent().getStringExtra("horaires");
        String distance = getIntent().getStringExtra("distance");

        ((TextView) findViewById(R.id.tvNom)).setText(nom);
        ((TextView) findViewById(R.id.tvAdresse)).setText(adresse);
        ((TextView) findViewById(R.id.tvTelephone)).setText(telephone);
        ((TextView) findViewById(R.id.tvHoraires)).setText(horaires);
        ((TextView) findViewById(R.id.tvDistance)).setText(getString(R.string.detail_distance_value, distance));

        Button btnCall = findViewById(R.id.btnCall);
        Button btnReserve = findViewById(R.id.btnReserve);
        Button btnBack = findViewById(R.id.btnBack);

        // Intent implicite : ouvre l'application Telephone avec le numero deja saisi
        btnCall.setOnClickListener(v -> appeler(telephone));

        btnReserve.setOnClickListener(v -> {
            Intent intent = new Intent(PharmacieDetailActivity.this, ReservationActivity.class);
            intent.putExtra("pharmacie", nom);
            startActivity(intent);
        });

        btnBack.setOnClickListener(v -> finish());
    }

    /** Ouvre le composeur (ACTION_DIAL) : aucune permission requise, l'utilisateur valide l'appel. */
    private void appeler(String telephone) {
        String numero = telephone == null ? "" : telephone.replaceAll("[^0-9+]", "");
        if (numero.isEmpty()) {
            Toast.makeText(this, R.string.err_no_phone, Toast.LENGTH_LONG).show();
            return;
        }
        Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + numero));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.err_no_dialer, Toast.LENGTH_LONG).show();
        }
    }
}
