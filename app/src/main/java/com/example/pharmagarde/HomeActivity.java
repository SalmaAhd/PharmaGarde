/*
 * Projet : PharmaGarde / MediTrack
 * Fichier : HomeActivity.java
 * Description : Ecran d'accueil : choix de la ville, acces aux fonctionnalites, menu d'options et cycle de vie
 * Responsable(s) :
 * - Ait Ahmiddouch Salma
 * - El Fatimi Hind
 * - Hibti Yassmine
 */
package com.example.pharmagarde;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    private static final String TAG = "CYCLE_VIE";

    private Spinner spinnerVille;
    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        Outils.configurerToolbar(this, R.string.home_title, false);
        Log.d(TAG, "HomeActivity : onCreate()");

        email = getIntent().getStringExtra("email");
        if (email == null) {
            email = Session.currentEmail;
        }

        TextView tvWelcome = findViewById(R.id.tvWelcome);
        DatabaseHelper db = new DatabaseHelper(this);
        String[] utilisateur = db.getUtilisateur(email);
        String nom = (utilisateur != null) ? utilisateur[0] : "";
        tvWelcome.setText(getString(R.string.home_welcome, nom));

        // Spinner + ArrayAdapter (donnees fictives)
        spinnerVille = findViewById(R.id.spinnerVille);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, Session.VILLES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerVille.setAdapter(adapter);
        spinnerVille.setSelection(Session.indexVille(Session.currentVilleDefaut));

        Button btnPharmacies = findViewById(R.id.btnPharmacies);
        Button btnSearch = findViewById(R.id.btnSearchMed);
        Button btnReservations = findViewById(R.id.btnMyReservations);

        btnPharmacies.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, PharmaciesGardeActivity.class);
            intent.putExtra("ville", spinnerVille.getSelectedItem().toString());
            startActivity(intent);
        });

        btnSearch.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, SearchMedicamentActivity.class);
            intent.putExtra("email", email);
            startActivity(intent);
        });

        btnReservations.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, MesReservationsActivity.class);
            intent.putExtra("email", email);
            startActivity(intent);
        });
    }

    // ---------------------- Menu d'options ----------------------

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_profil) {
            Intent intent = new Intent(HomeActivity.this, ProfilActivity.class);
            intent.putExtra("email", email);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_apropos) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.about_title)
                    .setMessage(R.string.about_msg)
                    .setPositiveButton(R.string.btn_ok, null)
                    .show();
            return true;
        } else if (id == R.id.action_logout) {
            Outils.confirmerDeconnexion(this);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ---------------------- Cycle de vie ----------------------

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "HomeActivity : onStart()");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "HomeActivity : onResume()");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "HomeActivity : onPause()");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "HomeActivity : onStop()");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "HomeActivity : onDestroy()");
    }
}
