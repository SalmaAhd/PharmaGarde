/*
 * Projet : PharmaGarde / MediTrack
 * Fichier : ReservationActivity.java
 * Description : Formulaire de reservation (validation quantite, date et heure) : creation ou modification (SQLite)
 * Responsable(s) :
 * - Ait Ahmiddouch Salma
 * - El Fatimi Hind
 * - Hibti Yassmine
 */
package com.example.pharmagarde;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class ReservationActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private Spinner spinnerPharmacie;
    private Spinner spinnerMedicament;
    private EditText etQuantity;
    private TextView tvDate;
    private TextView tvTime;
    private RadioButton rbPickup;
    private RadioButton rbDelivery;
    private CheckBox cbPrescription;

    private final ArrayList<Pharmacie> pharmacies = new ArrayList<>();
    private final ArrayList<Medicament> medicaments = new ArrayList<>();

    private String dateChoisie = null;
    private String heureChoisie = null;

    /** -1 : nouvelle reservation ; sinon identifiant de la reservation a modifier. */
    private int reservationId = -1;
    private boolean modeEdition = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation);

        reservationId = getIntent().getIntExtra("reservationId", -1);
        modeEdition = (reservationId != -1);
        Outils.configurerToolbar(this, modeEdition ? R.string.res_title_edit : R.string.res_title, true);

        db = new DatabaseHelper(this);
        spinnerPharmacie = findViewById(R.id.spinnerPharmacie);
        spinnerMedicament = findViewById(R.id.spinnerMedicament);
        etQuantity = findViewById(R.id.etQuantity);
        tvDate = findViewById(R.id.tvDate);
        tvTime = findViewById(R.id.tvTime);
        rbPickup = findViewById(R.id.rbPickup);
        rbDelivery = findViewById(R.id.rbDelivery);
        cbPrescription = findViewById(R.id.cbPrescription);
        Button btnDate = findViewById(R.id.btnPickDate);
        Button btnTime = findViewById(R.id.btnPickTime);
        Button btnConfirm = findViewById(R.id.btnConfirm);

        // ----- Spinners alimentes par la base de donnees -----
        ArrayList<String> nomsPharmacies = new ArrayList<>();
        for (Pharmacie p : db.getPharmacies(null)) {
            pharmacies.add(p);
            nomsPharmacies.add(p.nom + " (" + p.ville + ")");
        }
        ArrayList<String> nomsMedicaments = new ArrayList<>();
        for (Medicament m : db.getMedicaments()) {
            if (m.disponible) {
                medicaments.add(m);
                nomsMedicaments.add(m.nom);
            }
        }
        ArrayAdapter<String> adapterP = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, nomsPharmacies);
        adapterP.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPharmacie.setAdapter(adapterP);

        ArrayAdapter<String> adapterM = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, nomsMedicaments);
        adapterM.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMedicament.setAdapter(adapterM);

        // ----- Pre-selection a partir des donnees recues (getStringExtra) -----
        selectionnerPharmacie(getIntent().getStringExtra("pharmacie"));
        selectionnerMedicament(getIntent().getStringExtra("medicament"));

        // ----- Mode modification : on charge la reservation depuis la base -----
        if (modeEdition) {
            Reservation r = db.getReservation(reservationId);
            if (r != null) {
                selectionnerPharmacie(r.pharmacie);
                selectionnerMedicament(r.medicament);
                etQuantity.setText(String.valueOf(r.quantite));
                dateChoisie = r.date;
                heureChoisie = r.heure;
                if (r.mode.equals(getString(R.string.rb_delivery))) {
                    rbDelivery.setChecked(true);
                } else {
                    rbPickup.setChecked(true);
                }
            }
            btnConfirm.setText(R.string.btn_save_changes);
        }

        // ----- Restauration apres rotation de l'ecran -----
        if (savedInstanceState != null) {
            dateChoisie = savedInstanceState.getString("dateChoisie");
            heureChoisie = savedInstanceState.getString("heureChoisie");
        }
        afficherDateHeure();

        btnDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            DatePickerDialog dialog = new DatePickerDialog(this,
                    (view, year, month, dayOfMonth) -> {
                        dateChoisie = String.format(Locale.FRANCE, "%02d/%02d/%04d",
                                dayOfMonth, month + 1, year);
                        afficherDateHeure();
                    },
                    c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
            dialog.getDatePicker().setMinDate(c.getTimeInMillis() - 1000);
            dialog.show();
        });

        btnTime.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            TimePickerDialog dialog = new TimePickerDialog(this,
                    (view, hourOfDay, minute) -> {
                        heureChoisie = String.format(Locale.FRANCE, "%02d:%02d", hourOfDay, minute);
                        afficherDateHeure();
                    },
                    c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true);
            dialog.show();
        });

        btnConfirm.setOnClickListener(v -> confirmer());
    }

    private void selectionnerPharmacie(String nom) {
        if (nom == null) return;
        for (int i = 0; i < pharmacies.size(); i++) {
            if (pharmacies.get(i).nom.equals(nom)) {
                spinnerPharmacie.setSelection(i);
                return;
            }
        }
    }

    private void selectionnerMedicament(String nom) {
        if (nom == null) return;
        for (int i = 0; i < medicaments.size(); i++) {
            if (medicaments.get(i).nom.equals(nom)) {
                spinnerMedicament.setSelection(i);
                return;
            }
        }
    }

    private void afficherDateHeure() {
        tvDate.setText(dateChoisie == null
                ? getString(R.string.res_date_none)
                : getString(R.string.res_date, dateChoisie));
        tvTime.setText(heureChoisie == null
                ? getString(R.string.res_time_none)
                : getString(R.string.res_time, heureChoisie));
    }

    private void confirmer() {
        int quantite = Validation.quantite(etQuantity.getText().toString());
        if (quantite == 0) {
            etQuantity.setError(getString(R.string.err_quantity_range));
            return;
        }
        if (dateChoisie == null || heureChoisie == null) {
            Toast.makeText(this, R.string.err_date_time, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!Validation.dateHeureFuture(dateChoisie, heureChoisie, System.currentTimeMillis())) {
            Toast.makeText(this, R.string.err_date_past, Toast.LENGTH_LONG).show();
            return;
        }
        if (pharmacies.isEmpty() || medicaments.isEmpty()) {
            return;
        }

        final Pharmacie pharmacie = pharmacies.get(spinnerPharmacie.getSelectedItemPosition());
        final Medicament medicament = medicaments.get(spinnerMedicament.getSelectedItemPosition());
        final int quantiteFinale = quantite;
        final String mode = getString(rbDelivery.isChecked() ? R.string.rb_delivery : R.string.rb_pickup);
        String ordonnance = getString(cbPrescription.isChecked() ? R.string.btn_yes : R.string.btn_no);

        String resume = getString(R.string.confirm_msg, pharmacie.nom, medicament.nom,
                String.valueOf(quantiteFinale), dateChoisie, heureChoisie, mode, ordonnance);

        new AlertDialog.Builder(this)
                .setTitle(modeEdition ? R.string.res_title_edit : R.string.confirm_title)
                .setMessage(resume)
                .setPositiveButton(R.string.btn_yes, (dialog, which) -> {
                    if (modeEdition) {
                        // UPDATE
                        db.modifierReservation(reservationId, pharmacie.nom, medicament.nom,
                                quantiteFinale, dateChoisie, heureChoisie, mode);
                        Toast.makeText(this, R.string.msg_reservation_updated, Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        // CREATE
                        db.ajouterReservation(Session.currentEmail, new Reservation(0, pharmacie.nom,
                                medicament.nom, quantiteFinale, dateChoisie, heureChoisie, mode,
                                Reservation.EN_ATTENTE));
                        Intent intent = new Intent(ReservationActivity.this, MesReservationsActivity.class);
                        intent.putExtra("confirmation",
                                getString(R.string.msg_reservation_done, medicament.nom, pharmacie.nom));
                        startActivity(intent);
                        finish();
                    }
                })
                .setNegativeButton(R.string.btn_no, null)
                .show();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("dateChoisie", dateChoisie);
        outState.putString("heureChoisie", heureChoisie);
    }
}
