/*
 * Projet : PharmaGarde / MediTrack
 * Fichier : ReservationActivity.java
 * Description : Formulaire de reservation : quantite, date, heure, mode de retrait et confirmation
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

    private Spinner spinnerPharmacie;
    private Spinner spinnerMedicament;
    private EditText etQuantity;
    private TextView tvDate;
    private TextView tvTime;
    private RadioButton rbDelivery;
    private CheckBox cbPrescription;

    private final ArrayList<Pharmacie> pharmacies = new ArrayList<>();
    private final ArrayList<Medicament> medicaments = new ArrayList<>();

    private String dateChoisie = null;
    private String heureChoisie = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation);
        Outils.configurerToolbar(this, R.string.res_title, true);

        spinnerPharmacie = findViewById(R.id.spinnerPharmacie);
        spinnerMedicament = findViewById(R.id.spinnerMedicament);
        etQuantity = findViewById(R.id.etQuantity);
        tvDate = findViewById(R.id.tvDate);
        tvTime = findViewById(R.id.tvTime);
        rbDelivery = findViewById(R.id.rbDelivery);
        cbPrescription = findViewById(R.id.cbPrescription);
        Button btnDate = findViewById(R.id.btnPickDate);
        Button btnTime = findViewById(R.id.btnPickTime);
        Button btnConfirm = findViewById(R.id.btnConfirm);

        // ----- Spinners alimentes par des donnees fictives -----
        ArrayList<String> nomsPharmacies = new ArrayList<>();
        for (Pharmacie p : FakeData.PHARMACIES) {
            pharmacies.add(p);
            nomsPharmacies.add(p.nom + " (" + p.ville + ")");
        }
        ArrayList<String> nomsMedicaments = new ArrayList<>();
        for (Medicament m : FakeData.MEDICAMENTS) {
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
        String pharmacieRecue = getIntent().getStringExtra("pharmacie");
        if (pharmacieRecue != null) {
            for (int i = 0; i < pharmacies.size(); i++) {
                if (pharmacies.get(i).nom.equals(pharmacieRecue)) {
                    spinnerPharmacie.setSelection(i);
                    break;
                }
            }
        }
        String medicamentRecu = getIntent().getStringExtra("medicament");
        if (medicamentRecu != null) {
            for (int i = 0; i < medicaments.size(); i++) {
                if (medicaments.get(i).nom.equals(medicamentRecu)) {
                    spinnerMedicament.setSelection(i);
                    break;
                }
            }
        }

        // ----- Restauration apres rotation de l'ecran -----
        if (savedInstanceState != null) {
            dateChoisie = savedInstanceState.getString("dateChoisie");
            heureChoisie = savedInstanceState.getString("heureChoisie");
        }
        afficherDateHeure();

        // ----- DatePickerDialog -----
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

        // ----- TimePickerDialog -----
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

    private void afficherDateHeure() {
        tvDate.setText(dateChoisie == null
                ? getString(R.string.res_date_none)
                : getString(R.string.res_date, dateChoisie));
        tvTime.setText(heureChoisie == null
                ? getString(R.string.res_time_none)
                : getString(R.string.res_time, heureChoisie));
    }

    private void confirmer() {
        int quantite;
        try {
            quantite = Integer.parseInt(etQuantity.getText().toString().trim());
        } catch (NumberFormatException e) {
            quantite = 0;
        }
        if (quantite <= 0) {
            etQuantity.setError(getString(R.string.err_quantity));
            return;
        }
        if (dateChoisie == null || heureChoisie == null) {
            Toast.makeText(this, R.string.err_date_time, Toast.LENGTH_SHORT).show();
            return;
        }

        final Pharmacie pharmacie = pharmacies.get(spinnerPharmacie.getSelectedItemPosition());
        final Medicament medicament = medicaments.get(spinnerMedicament.getSelectedItemPosition());
        final int quantiteFinale = quantite;
        final String mode = getString(rbDelivery.isChecked() ? R.string.rb_delivery : R.string.rb_pickup);
        String ordonnance = getString(cbPrescription.isChecked() ? R.string.btn_yes : R.string.btn_no);

        String resume = getString(R.string.confirm_msg, pharmacie.nom, medicament.nom,
                String.valueOf(quantiteFinale), dateChoisie, heureChoisie, mode, ordonnance);

        // ----- AlertDialog de confirmation -----
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_title)
                .setMessage(resume)
                .setPositiveButton(R.string.btn_yes, (dialog, which) -> {
                    FakeData.RESERVATIONS.add(new Reservation(pharmacie.nom, medicament.nom,
                            quantiteFinale, dateChoisie, heureChoisie, mode,
                            Reservation.EN_ATTENTE));
                    Intent intent = new Intent(ReservationActivity.this, MesReservationsActivity.class);
                    intent.putExtra("confirmation",
                            getString(R.string.msg_reservation_done, medicament.nom, pharmacie.nom));
                    startActivity(intent);
                    finish();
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
