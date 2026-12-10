 /*
 * Projet : PharmaGarde / MediTrack
 * Fichier : RegisterActivity.java
 * Description : Ecran d'inscription (validation des saisies, enregistrement du compte dans SQLite)
 * Responsable(s) :
 * - Ait Ahmiddouch Salma
 * - El Fatimi Hind
 * - Hibti Yassmine
 */
        package com.example.pharmagarde;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    private EditText etName;
    private EditText etPhone;
    private EditText etEmail;
    private EditText etPassword;
    private CheckBox cbTerms;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        Outils.configurerToolbar(this, R.string.register_title, true);

        db = new DatabaseHelper(this);
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        cbTerms = findViewById(R.id.cbTerms);
        Button btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> sInscrire());
    }

    private void sInscrire() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim().toLowerCase();
        String password = etPassword.getText().toString();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, R.string.err_empty, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!Validation.nomValide(name)) {
            etName.setError(getString(R.string.err_name));
            return;
        }
        if (!Validation.telephoneValide(phone)) {
            etPhone.setError(getString(R.string.err_phone));
            return;
        }
        if (!Validation.emailValide(email)) {
            etEmail.setError(getString(R.string.err_email_format));
            return;
        }
        if (!Validation.motDePasseValide(password)) {
            etPassword.setError(getString(R.string.err_password_weak));
            return;
        }
        if (db.emailExiste(email)) {
            etEmail.setError(getString(R.string.err_email_exists));
            return;
        }
        if (!cbTerms.isChecked()) {
            Toast.makeText(this, R.string.err_terms, Toast.LENGTH_SHORT).show();
            return;
        }

        db.ajouterUtilisateur(email, password, name, phone, "Casablanca");
        Toast.makeText(this, R.string.msg_account_created, Toast.LENGTH_LONG).show();

        // Retour a la connexion avec l'email pre-rempli (putExtra)
        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
        intent.putExtra("email", email);
        startActivity(intent);
        finish();
    }
}