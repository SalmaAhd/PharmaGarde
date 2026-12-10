/*
 * Projet : PharmaGarde / MediTrack
 * Fichier : LoginActivity.java
 * Description : Ecran de connexion (validation de la saisie, verification dans la base SQLite)
 * Responsable(s) :
 * - Ait Ahmiddouch Salma
 * - El Fatimi Hind
 * - Hibti Yassmine
 */
package com.example.pharmagarde;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail;
    private EditText etPassword;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = new DatabaseHelper(this);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvRegister = findViewById(R.id.tvRegister);

        // Email recu depuis l'ecran d'inscription (getStringExtra)
        String emailRecu = getIntent().getStringExtra("email");
        if (emailRecu != null) {
            etEmail.setText(emailRecu);
        }

        btnLogin.setOnClickListener(v -> seConnecter());

        tvRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }

    private void seConnecter() {
        String email = etEmail.getText().toString().trim().toLowerCase();
        String password = etPassword.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, R.string.err_empty, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!Validation.emailValide(email)) {
            etEmail.setError(getString(R.string.err_email_format));
            return;
        }

        String[] user = db.verifierConnexion(email, password);
        if (user == null) {
            Toast.makeText(this, R.string.err_credentials, Toast.LENGTH_SHORT).show();
            return;
        }

        Session.currentEmail = email;
        Session.currentVilleDefaut = user[2];

        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
        intent.putExtra("email", email);
        startActivity(intent);
        finish();
    }
}
