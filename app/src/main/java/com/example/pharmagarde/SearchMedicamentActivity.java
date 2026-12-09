/*
 * Projet : PharmaGarde / MediTrack
 * Fichier : SearchMedicamentActivity.java
 * Description : Recherche de medicaments avec filtre de disponibilite (ListView + ArrayAdapter)
 * Responsable(s) :
 * - Ait Ahmiddouch Salma
 * - El Fatimi Hind
 * - Hibti Yassmine
 */
package com.example.pharmagarde;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class SearchMedicamentActivity extends AppCompatActivity {

    private EditText etSearch;
    private CheckBox cbAvailable;

    private final ArrayList<Medicament> medicamentsAffiches = new ArrayList<>();
    private final ArrayList<String> items = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_medicament);
        Outils.configurerToolbar(this, R.string.search_title, true);
        db = new DatabaseHelper(this);

        etSearch = findViewById(R.id.etSearch);
        cbAvailable = findViewById(R.id.cbAvailableOnly);
        Button btnSearch = findViewById(R.id.btnSearch);
        ListView listView = findViewById(R.id.listMedicaments);

        adapter = new ArrayAdapter<>(this, R.layout.item_row, R.id.tvItem, items);
        listView.setAdapter(adapter);
        listView.setEmptyView(findViewById(R.id.tvEmpty));

        filtrer();

        btnSearch.setOnClickListener(v -> filtrer());
        cbAvailable.setOnCheckedChangeListener((buttonView, isChecked) -> filtrer());

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Medicament m = medicamentsAffiches.get(position);
            if (!m.disponible) {
                Toast.makeText(this, R.string.msg_med_unavailable, Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(SearchMedicamentActivity.this, ReservationActivity.class);
            intent.putExtra("medicament", m.nom);
            startActivity(intent);
        });
    }

    private void filtrer() {
        String recherche = etSearch.getText().toString().trim().toLowerCase();
        boolean seulementDisponibles = cbAvailable.isChecked();

        medicamentsAffiches.clear();
        items.clear();
        for (Medicament m : db.getMedicaments()) {
            if (!m.nom.toLowerCase().contains(recherche)) continue;
            if (seulementDisponibles && !m.disponible) continue;
            medicamentsAffiches.add(m);
            String statut = getString(m.disponible ? R.string.status_available : R.string.status_out);
            items.add(getString(R.string.med_item, m.nom, m.categorie, statut));
        }
        adapter.notifyDataSetChanged();
    }
}
