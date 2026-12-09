/*
 * Projet : PharmaGarde / MediTrack
 * Fichier : ProfilActivity.java
 * Description : Profil de l'utilisateur : modification des informations et deconnexion
 * Responsable(s) :
 * - Ait Ahmiddouch Salma
 * - El Fatimi Hind
 * - Hibti Yassmine
 */
package com.example.pharmagarde;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProfilActivity extends AppCompatActivity {

    private EditText etName;
    private EditText etPhone;
    private Spinner spinnerVille;
    private String email;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profil);
        Outils.configurerToolbar(this, R.string.profile_title, true);
        db = new DatabaseHelper(this);

        email = getIntent().getStringExtra("email");
        if (email == null) {
            email = Session.currentEmail;
        }

        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        spinnerVille = findViewById(R.id.spinnerVille);
        TextView tvEmail = findViewById(R.id.tvEmail);
        Button btnSave = findViewById(R.id.btnSave);
        Button btnLogout = findViewById(R.id.btnLogout);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, Session.VILLES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerVille.setAdapter(adapter);

        String[] user = db.getUtilisateur(email);
        tvEmail.setText(getString(R.string.label_email, email));
        if (user != null) {
            etName.setText(user[0]);
            etPhone.setText(user[1]);
            spinnerVille.setSelection(Session.indexVille(user[2]));
        }

        btnSave.setOnClickListener(v -> {
            String ville = spinnerVille.getSelectedItem().toString();
            db.modifierUtilisateur(email, etName.getText().toString().trim(),
                    etPhone.getText().toString().trim(), ville);
            Session.currentVilleDefaut = ville;
            Toast.makeText(this, R.string.msg_saved, Toast.LENGTH_SHORT).show();
        });

        btnLogout.setOnClickListener(v -> Outils.confirmerDeconnexion(this));
    }
}
