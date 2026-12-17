
/*
 * Projet : EcoAchats
 * Fichier : GaspillageActivity.java
 * Description : Enregistrement et suivi du gaspillage
 *               alimentaire avec SQLite.
 *
 * Responsables :
 * - OUELDHOUIS Yassine
 * - BENFAL Abderrahmane
 * - HESSANI Ahmed
 */

package com.example.ecoachats;

import android.app.AlertDialog;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class GaspillageActivity extends AppCompatActivity {

    // Composants graphiques
    private EditText editNomGaspillage, editQuantiteGaspillage;
    private Spinner spinnerRaison;
    private Button btnAjouterGaspillage, btnRetourGaspillage;
    private TextView txtBilanGaspillage, txtConseilGaspillage;
    private ListView listGaspillage;

    // Liste d'affichage et adaptateur
    private ArrayList<ProduitGaspille> produitsGaspilles;
    private ArrayAdapter<ProduitGaspille> adapter;

    // Base de données SQLite
    private DatabaseHelper dbHelper;

    // Classe représentant un gaspillage
    static class ProduitGaspille {

        long id;
        String nom;
        String quantite;
        String raison;
        long date;

        ProduitGaspille(long id, String nom,
                        String quantite, String raison,
                        long date) {

            this.id = id;
            this.nom = nom;
            this.quantite = quantite;
            this.raison = raison;
            this.date = date;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gaspillage);

        // 1. Récupération des composants XML
        editNomGaspillage =
                findViewById(R.id.editNomGaspillage);

        editQuantiteGaspillage =
                findViewById(R.id.editQuantiteGaspillage);

        spinnerRaison = findViewById(R.id.spinnerRaison);

        btnAjouterGaspillage =
                findViewById(R.id.btnAjouterGaspillage);

        btnRetourGaspillage =
                findViewById(R.id.btnRetourGaspillage);

        txtBilanGaspillage =
                findViewById(R.id.txtBilanGaspillage);

        txtConseilGaspillage =
                findViewById(R.id.txtConseilGaspillage);

        listGaspillage = findViewById(R.id.listGaspillage);

        // 2. Initialiser la base SQLite
        dbHelper = new DatabaseHelper(this);

        // 3. Initialiser la liste d'affichage
        produitsGaspilles = new ArrayList<>();

        // 4. Les raisons possibles
        String[] raisons = {
                "Date de péremption dépassée",
                "Produit abîmé",
                "Quantité excessive",
                "Restes non consommés",
                "Autre raison"
        };

        ArrayAdapter<String> adapterRaisons =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        raisons
                );

        adapterRaisons.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerRaison.setAdapter(adapterRaisons);

        // 5. Adaptateur personnalisé : cartes
        adapter = new ArrayAdapter<ProduitGaspille>(
                this,
                android.R.layout.simple_list_item_1,
                produitsGaspilles
        ) {

            @Override
            public View getView(int position,
                                View convertView,
                                ViewGroup parent) {

                ProduitGaspille produit = getItem(position);

                LinearLayout carte =
                        new LinearLayout(GaspillageActivity.this);

                carte.setOrientation(LinearLayout.VERTICAL);
                carte.setPadding(20, 14, 20, 14);

                GradientDrawable fond =
                        new GradientDrawable();

                fond.setColor(Color.WHITE);
                fond.setCornerRadius(18);
                fond.setStroke(
                        2,
                        Color.rgb(230, 190, 150)
                );

                carte.setBackground(fond);
                carte.setElevation(3);

                // Nom du produit
                TextView txtNom =
                        new TextView(GaspillageActivity.this);

                txtNom.setText(produit.nom);
                txtNom.setTextSize(18);
                txtNom.setTypeface(null, Typeface.BOLD);
                txtNom.setTextColor(Color.rgb(46, 125, 50));

                // Quantité
                TextView txtQuantite =
                        new TextView(GaspillageActivity.this);

                txtQuantite.setText(
                        "Quantité gaspillée : " + produit.quantite
                );

                txtQuantite.setTextSize(14);
                txtQuantite.setTextColor(Color.DKGRAY);

                // Raison
                TextView txtRaison =
                        new TextView(GaspillageActivity.this);

                txtRaison.setText(
                        "Raison : " + produit.raison
                );

                txtRaison.setTextSize(14);
                txtRaison.setTextColor(
                        Color.rgb(210, 100, 25)
                );

                // Date d'enregistrement
                TextView txtDate =
                        new TextView(GaspillageActivity.this);

                txtDate.setText(
                        "Enregistré le : " +
                                formaterDate(produit.date)
                );

                txtDate.setTextSize(12);
                txtDate.setTextColor(Color.GRAY);

                carte.addView(txtNom);
                carte.addView(txtQuantite);
                carte.addView(txtRaison);
                carte.addView(txtDate);

                return carte;
            }
        };

        listGaspillage.setAdapter(adapter);

        // 6. Charger l'historique depuis SQLite
        chargerGaspillage();

        // 7. Ajouter un gaspillage dans SQLite
        btnAjouterGaspillage.setOnClickListener(v -> {

            String nom = editNomGaspillage
                    .getText().toString().trim();

            String quantite = editQuantiteGaspillage
                    .getText().toString().trim();

            String raison = spinnerRaison
                    .getSelectedItem().toString();

            if (nom.isEmpty() || quantite.isEmpty()) {

                Toast.makeText(
                        this,
                        "Veuillez remplir tous les champs",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            long date = System.currentTimeMillis();

            long resultat = dbHelper.ajouterGaspillage(
                    nom, quantite, raison, date
            );

            if (resultat != -1) {

                chargerGaspillage();

                editNomGaspillage.setText("");
                editQuantiteGaspillage.setText("");
                spinnerRaison.setSelection(0);

                Toast.makeText(
                        this,
                        "Gaspillage enregistré dans SQLite",
                        Toast.LENGTH_SHORT
                ).show();

            } else {

                Toast.makeText(
                        this,
                        "Erreur lors de l'enregistrement",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        // 8. PopupMenu sur chaque carte
        listGaspillage.setOnItemClickListener(
                (parent, view, position, id) -> {

                    ProduitGaspille produit =
                            produitsGaspilles.get(position);

                    PopupMenu menu = new PopupMenu(
                            GaspillageActivity.this,
                            view
                    );

                    menu.getMenu().add("Voir les détails");
                    menu.getMenu().add("Supprimer");

                    menu.setOnMenuItemClickListener(item -> {

                        String action =
                                item.getTitle().toString();

                        if (action.equals("Voir les détails")) {
                            afficherDetails(produit);
                            return true;
                        }

                        if (action.equals("Supprimer")) {
                            confirmerSuppression(produit);
                            return true;
                        }

                        return false;
                    });

                    menu.show();
                }
        );

        // 9. Retour à l'accueil
        btnRetourGaspillage.setOnClickListener(
                v -> finish()
        );
    }

    // 10. Charger les données depuis SQLite
    private void chargerGaspillage() {

        produitsGaspilles.clear();

        Cursor cursor = dbHelper.afficherGaspillage();

        try {

            int indexId =
                    cursor.getColumnIndexOrThrow("_id");

            int indexNom =
                    cursor.getColumnIndexOrThrow("nom");

            int indexQuantite =
                    cursor.getColumnIndexOrThrow("quantite");

            int indexRaison =
                    cursor.getColumnIndexOrThrow("raison");

            int indexDate =
                    cursor.getColumnIndexOrThrow(
                            "date_enregistrement"
                    );

            while (cursor.moveToNext()) {

                long id = cursor.getLong(indexId);
                String nom = cursor.getString(indexNom);
                String quantite = cursor.getString(indexQuantite);
                String raison = cursor.getString(indexRaison);

                long date = Long.parseLong(
                        cursor.getString(indexDate)
                );

                produitsGaspilles.add(
                        new ProduitGaspille(
                                id, nom, quantite, raison, date
                        )
                );
            }

        } finally {
            cursor.close();
        }

        adapter.notifyDataSetChanged();
        actualiserBilan();
    }

    // 11. Afficher les détails
    private void afficherDetails(ProduitGaspille produit) {

        String message =
                "Quantité : " + produit.quantite
                        + "\nRaison : " + produit.raison
                        + "\nDate : " + formaterDate(produit.date);

        new AlertDialog.Builder(this)
                .setTitle(produit.nom)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    // 12. Supprimer avec confirmation
    private void confirmerSuppression(ProduitGaspille produit) {

        new AlertDialog.Builder(this)
                .setTitle("Supprimer un enregistrement")
                .setMessage(
                        "Voulez-vous supprimer " + produit.nom
                                + " de l'historique ?"
                )
                .setPositiveButton(
                        "Supprimer",
                        (dialog, which) -> {

                            int resultat =
                                    dbHelper.supprimerGaspillage(
                                            produit.id
                                    );

                            if (resultat > 0) {

                                chargerGaspillage();

                                Toast.makeText(
                                        this,
                                        "Enregistrement supprimé",
                                        Toast.LENGTH_SHORT
                                ).show();

                            } else {

                                Toast.makeText(
                                        this,
                                        "Suppression impossible",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        }
                )
                .setNegativeButton("Annuler", null)
                .show();
    }

    // 13. Actualiser le bilan
    private void actualiserBilan() {

        int total = produitsGaspilles.size();
        int nbPeremption = 0;

        for (ProduitGaspille produit : produitsGaspilles) {

            if (produit.raison.equals(
                    "Date de péremption dépassée")) {

                nbPeremption++;
            }
        }

        txtBilanGaspillage.setText(
                "Enregistrements de gaspillage : " + total
        );

        if (total == 0) {

            txtConseilGaspillage.setText(
                    "Aucun gaspillage enregistré."
            );

        } else {

            txtConseilGaspillage.setText(
                    "Dont " + nbPeremption
                            + " lié(s) à la péremption."
            );
        }
    }

    // 14. Formater la date
    private String formaterDate(long date) {

        if (date <= 0) {
            return "Date inconnue";
        }

        SimpleDateFormat format =
                new SimpleDateFormat(
                        "dd/MM/yyyy",
                        Locale.FRANCE
                );

        return format.format(new Date(date));
    }

    // 15. Recharger au retour sur l'écran
    @Override
    protected void onResume() {
        super.onResume();

        if (dbHelper != null && adapter != null) {
            chargerGaspillage();
        }
    }

    // 16. Fermer la connexion SQLite
    @Override
    protected void onDestroy() {

        if (dbHelper != null) {
            dbHelper.close();
        }

        super.onDestroy();
    }
}
