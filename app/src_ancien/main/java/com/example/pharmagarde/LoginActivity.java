/*
 * Projet : PharmaGarde / MediTrack
 * Fichier : LoginActivity.java
 * Description : Ecran de connexion (email et mot de passe fictifs)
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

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

        String[] user = FakeData.USERS.get(email);
        if (user == null || !user[0].equals(password)) {
            Toast.makeText(this, R.string.err_credentials, Toast.LENGTH_SHORT).show();
            return;
        }

        FakeData.currentEmail = email;
        FakeData.currentVilleDefaut = user[3];

        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
        intent.putExtra("email", email);
        startActivity(intent);
        finish();
    }
}
