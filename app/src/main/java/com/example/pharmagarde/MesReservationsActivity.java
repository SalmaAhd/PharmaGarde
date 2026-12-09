/*
 * Projet : PharmaGarde / MediTrack
 * Fichier : MesReservationsActivity.java
 * Description : Liste des reservations (lecture SQLite), PopupMenu : details, modification, suppression
 * Responsable(s) :
 * - Ait Ahmiddouch Salma
 * - El Fatimi Hind
 * - Hibti Yassmine
 */
package com.example.pharmagarde;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MesReservationsActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private final ArrayList<Reservation> reservations = new ArrayList<>();
    private final ArrayList<String> items = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mes_reservations);
        Outils.configurerToolbar(this, R.string.myres_title, true);

        db = new DatabaseHelper(this);
        ListView listView = findViewById(R.id.listReservations);
        Button btnHome = findViewById(R.id.btnHome);

        adapter = new ArrayAdapter<>(this, R.layout.item_row, R.id.tvItem, items);
        listView.setAdapter(adapter);
        listView.setEmptyView(findViewById(R.id.tvEmpty));

        // Message de confirmation recu apres une reservation (getStringExtra)
        String confirmation = getIntent().getStringExtra("confirmation");
        if (confirmation != null) {
            Toast.makeText(this, confirmation, Toast.LENGTH_LONG).show();
        }

        listView.setOnItemClickListener((parent, view, position, id) -> {
            PopupMenu popup = new PopupMenu(MesReservationsActivity.this, view);
            popup.getMenuInflater().inflate(R.menu.popup_reservation, popup.getMenu());
            popup.setOnMenuItemClickListener(item -> gererActionPopup(item, position));
            popup.show();
        });

        btnHome.setOnClickListener(v -> {
            Intent intent = new Intent(MesReservationsActivity.this, HomeActivity.class);
            intent.putExtra("email", Session.currentEmail);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    /** La liste est rechargee depuis la base a chaque retour sur l'ecran (apres une modification par exemple). */
    @Override
    protected void onResume() {
        super.onResume();
        rafraichir();
    }

    private boolean gererActionPopup(MenuItem item, int position) {
        if (position >= reservations.size()) return false;
        final Reservation r = reservations.get(position);
        int id = item.getItemId();

        if (id == R.id.action_details) {
            String details = getString(R.string.details_msg, r.pharmacie, r.medicament,
                    String.valueOf(r.quantite), r.date, r.heure, r.mode);
            new AlertDialog.Builder(this)
                    .setTitle(R.string.details_title)
                    .setMessage(details)
                    .setPositiveButton(R.string.btn_ok, null)
                    .show();
            return true;
        } else if (id == R.id.action_edit) {
            Intent intent = new Intent(MesReservationsActivity.this, ReservationActivity.class);
            intent.putExtra("reservationId", r.id);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_cancel) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.cancel_title)
                    .setMessage(R.string.cancel_msg)
                    .setPositiveButton(R.string.btn_yes, (dialog, which) -> {
                        db.supprimerReservation(r.id);
                        rafraichir();
                        Toast.makeText(this, R.string.msg_cancelled, Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton(R.string.btn_no, null)
                    .show();
            return true;
        }
        return false;
    }

    /** READ : recharge les reservations de l'utilisateur depuis SQLite et met a jour la liste. */
    private void rafraichir() {
        reservations.clear();
        reservations.addAll(db.getReservations(Session.currentEmail));
        items.clear();
        for (Reservation r : reservations) {
            String statut = getString(r.statut == Reservation.CONFIRMEE
                    ? R.string.status_confirmed : R.string.status_pending);
            items.add(getString(R.string.myres_item, r.medicament, r.pharmacie, r.date, r.heure, statut));
        }
        adapter.notifyDataSetChanged();
    }
}
