/*
 * Projet : PharmaGarde / MediTrack
 * Fichier : MesReservationsActivity.java
 * Description : Liste des reservations de l'utilisateur, PopupMenu (details / annulation)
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

    private final ArrayList<String> items = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mes_reservations);
        Outils.configurerToolbar(this, R.string.myres_title, true);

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

        rafraichir();

        // PopupMenu associe a chaque element de la liste
        listView.setOnItemClickListener((parent, view, position, id) -> {
            PopupMenu popup = new PopupMenu(MesReservationsActivity.this, view);
            popup.getMenuInflater().inflate(R.menu.popup_reservation, popup.getMenu());
            popup.setOnMenuItemClickListener(item -> gererActionPopup(item, position));
            popup.show();
        });

        btnHome.setOnClickListener(v -> {
            Intent intent = new Intent(MesReservationsActivity.this, HomeActivity.class);
            intent.putExtra("email", FakeData.currentEmail);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private boolean gererActionPopup(MenuItem item, int position) {
        int id = item.getItemId();
        if (id == R.id.action_details) {
            Reservation r = FakeData.RESERVATIONS.get(position);
            String details = getString(R.string.details_msg, r.pharmacie, r.medicament,
                    String.valueOf(r.quantite), r.date, r.heure, r.mode);
            new AlertDialog.Builder(this)
                    .setTitle(R.string.details_title)
                    .setMessage(details)
                    .setPositiveButton(R.string.btn_ok, null)
                    .show();
            return true;
        } else if (id == R.id.action_cancel) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.cancel_title)
                    .setMessage(R.string.cancel_msg)
                    .setPositiveButton(R.string.btn_yes, (dialog, which) -> {
                        FakeData.RESERVATIONS.remove(position);
                        rafraichir();
                        Toast.makeText(this, R.string.msg_cancelled, Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton(R.string.btn_no, null)
                    .show();
            return true;
        }
        return false;
    }

    /** Reconstruit la liste a partir des donnees et actualise l'affichage. */
    private void rafraichir() {
        items.clear();
        for (Reservation r : FakeData.RESERVATIONS) {
            String statut = getString(r.statut == Reservation.CONFIRMEE
                    ? R.string.status_confirmed : R.string.status_pending);
            items.add(getString(R.string.myres_item, r.medicament, r.pharmacie, r.date, r.heure, statut));
        }
        adapter.notifyDataSetChanged();
    }
}
