/*
 * Projet : EcoAchats
 * Fichier : AlertesActivity.java
 * Description : Gestion des alertes de péremption
 *               à partir de la base SQLite.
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
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AlertesActivity extends AppCompatActivity {

    // =====================================
    // 1. Composants de l'interface
    // =====================================

    private TextView txtResumeAlertes;
    private Spinner spinnerAlertes;
    private ListView listAlertes;
    private Button btnActualiserAlertes, btnRetourAlertes;

    // =====================================
    // 2. Listes utilisées pour l'affichage
    // =====================================

    private ArrayList<ProduitAlerte> tousProduits;
    private ArrayList<ProduitAlerte> produitsAffiches;

    private ArrayAdapter<ProduitAlerte> adapter;

    // Base de données SQLite
    private DatabaseHelper dbHelper;

    // =====================================
    // 3. Classe représentant un produit
    // =====================================

    static class ProduitAlerte {

        String nom;
        String quantite;
        long expiration;

        ProduitAlerte(String nom,
                      String quantite,
                      long expiration) {

            this.nom = nom;
            this.quantite = quantite;
            this.expiration = expiration;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_alertes);

        // =====================================
        // 4. Récupération des composants XML
        // =====================================

        txtResumeAlertes =
                findViewById(R.id.txtResumeAlertes);

        spinnerAlertes =
                findViewById(R.id.spinnerAlertes);

        listAlertes =
                findViewById(R.id.listAlertes);

        btnActualiserAlertes =
                findViewById(R.id.btnActualiserAlertes);

        btnRetourAlertes =
                findViewById(R.id.btnRetourAlertes);

        // =====================================
        // 5. Initialisation de SQLite
        // =====================================

        dbHelper = new DatabaseHelper(this);

        tousProduits = new ArrayList<>();
        produitsAffiches = new ArrayList<>();

        // Les données fictives ont été supprimées.
        // Les produits seront chargés depuis SQLite.

        // =====================================
        // 6. Spinner : filtres disponibles
        // =====================================

        String[] filtres = {
                "Tous les produits",
                "Produits périmés",
                "Bientôt périmés",
                "Produits disponibles"
        };

        ArrayAdapter<String> spinnerAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        filtres
                );

        spinnerAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerAlertes.setAdapter(spinnerAdapter);

        // =====================================
        // 7. Adaptateur personnalisé
        // =====================================

        adapter = new ArrayAdapter<ProduitAlerte>(
                this,
                android.R.layout.simple_list_item_1,
                produitsAffiches
        ) {

            @Override
            public View getView(int position,
                                View convertView,
                                ViewGroup parent) {

                ProduitAlerte produit = getItem(position);

                long jours = joursRestants(
                        produit.expiration
                );

                // Définir le statut et sa couleur
                int couleur;
                String statut;

                if (jours < 0) {

                    couleur = Color.rgb(198, 40, 40);
                    statut = "PÉRIMÉ";

                } else if (jours <= 3) {

                    couleur = Color.rgb(230, 110, 0);
                    statut = "BIENTÔT PÉRIMÉ";

                } else {

                    couleur = Color.rgb(46, 125, 50);
                    statut = "DISPONIBLE";
                }

                // Création de la carte
                LinearLayout carte =
                        new LinearLayout(AlertesActivity.this);

                carte.setOrientation(LinearLayout.VERTICAL);
                carte.setPadding(20, 16, 20, 16);

                // Fond blanc avec bordure colorée
                GradientDrawable fond =
                        new GradientDrawable();

                fond.setColor(Color.WHITE);
                fond.setCornerRadius(18);
                fond.setStroke(3, couleur);

                carte.setBackground(fond);
                carte.setElevation(3);

                // Nom du produit
                TextView txtNom =
                        new TextView(AlertesActivity.this);

                txtNom.setText(produit.nom);
                txtNom.setTextSize(18);
                txtNom.setTypeface(null, Typeface.BOLD);
                txtNom.setTextColor(Color.DKGRAY);

                // Quantité
                TextView txtQuantite =
                        new TextView(AlertesActivity.this);

                txtQuantite.setText(
                        "Quantité : " + produit.quantite
                );

                txtQuantite.setTextSize(14);
                txtQuantite.setTextColor(Color.DKGRAY);

                // Date de péremption
                TextView txtDate =
                        new TextView(AlertesActivity.this);

                txtDate.setText(
                        "Expiration : " +
                                formaterDate(produit.expiration)
                );

                txtDate.setTextSize(14);
                txtDate.setTextColor(Color.DKGRAY);

                // Statut coloré
                TextView txtStatut =
                        new TextView(AlertesActivity.this);

                txtStatut.setText(statut);
                txtStatut.setTextColor(couleur);
                txtStatut.setTypeface(null, Typeface.BOLD);
                txtStatut.setTextSize(13);

                // Ajouter les informations dans la carte
                carte.addView(txtNom);
                carte.addView(txtQuantite);
                carte.addView(txtDate);
                carte.addView(txtStatut);

                return carte;
            }
        };

        listAlertes.setAdapter(adapter);

        // =====================================
        // 8. Filtrer les produits avec Spinner
        // =====================================

        spinnerAlertes.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        filtrerProduits(position);
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent) {
                    }
                }
        );

        // =====================================
        // 9. Afficher les détails d'un produit
        // =====================================

        listAlertes.setOnItemClickListener(
                (parent, view, position, id) -> {

                    ProduitAlerte produit =
                            produitsAffiches.get(position);

                    long jours =
                            joursRestants(produit.expiration);

                    String message;

                    if (jours < 0) {

                        message = "Ce produit est périmé depuis "
                                + Math.abs(jours)
                                + " jour(s).";

                    } else if (jours == 0) {

                        message = "Ce produit expire aujourd'hui.";

                    } else {

                        message = "Il reste " + jours
                                + " jour(s) avant expiration.";
                    }

                    new AlertDialog.Builder(
                            AlertesActivity.this
                    )
                            .setTitle(produit.nom)
                            .setMessage(
                                    "Quantité : " + produit.quantite
                                            + "\nExpiration : "
                                            + formaterDate(
                                            produit.expiration
                                    )
                                            + "\n\n" + message
                            )
                            .setPositiveButton("OK", null)
                            .show();
                }
        );

        // =====================================
        // 10. Actualiser les alertes
        // =====================================

        btnActualiserAlertes.setOnClickListener(v -> {

            // Relire les données depuis SQLite
            chargerProduitsSQLite();

            Toast.makeText(
                    this,
                    "Alertes actualisées depuis SQLite",
                    Toast.LENGTH_SHORT
            ).show();
        });

        // =====================================
        // 11. Retour à l'accueil
        // =====================================

        btnRetourAlertes.setOnClickListener(
                v -> finish()
        );

        // Premier chargement de la liste
        chargerProduitsSQLite();
    }

    // =========================================
    // 12. Charger les produits depuis SQLite
    // =========================================

    private void chargerProduitsSQLite() {

        tousProduits.clear();

        // Utiliser la table stock existante
        Cursor cursor = dbHelper.afficherStock();

        try {

            int indexNom =
                    cursor.getColumnIndexOrThrow("nom");

            int indexQuantite =
                    cursor.getColumnIndexOrThrow("quantite");

            int indexDate =
                    cursor.getColumnIndexOrThrow(
                            "date_expiration"
                    );

            while (cursor.moveToNext()) {

                String nom =
                        cursor.getString(indexNom);

                String quantite =
                        cursor.getString(indexQuantite);

                // La date a été sauvegardée
                // en millisecondes sous forme de texte.
                long expiration = Long.parseLong(
                        cursor.getString(indexDate)
                );

                tousProduits.add(
                        new ProduitAlerte(
                                nom,
                                quantite,
                                expiration
                        )
                );
            }

        } finally {
            cursor.close();
        }

        // Garder le filtre sélectionné
        filtrerProduits(
                spinnerAlertes.getSelectedItemPosition()
        );
    }

    // =========================================
    // 13. Filtrer selon le statut
    // =========================================

    private void filtrerProduits(int filtre) {

        produitsAffiches.clear();

        int nbPerimes = 0;
        int nbProches = 0;

        for (ProduitAlerte produit : tousProduits) {

            long jours =
                    joursRestants(produit.expiration);

            // Compter les produits périmés
            if (jours < 0) {

                nbPerimes++;

            } else if (jours <= 3) {

                nbProches++;
            }

            // Vérifier le filtre choisi
            boolean afficher =
                    filtre == 0
                            || (filtre == 1 && jours < 0)
                            || (filtre == 2
                            && jours >= 0 && jours <= 3)
                            || (filtre == 3 && jours > 3);

            if (afficher) {
                produitsAffiches.add(produit);
            }
        }

        // Actualiser les cartes
        adapter.notifyDataSetChanged();

        // Résumé des alertes
        txtResumeAlertes.setText(
                nbPerimes + " périmé(s)  |  "
                        + nbProches + " bientôt périmé(s)"
        );
    }

    // =========================================
    // 14. Calculer les jours restants
    // =========================================

    private long joursRestants(long expiration) {

        Calendar aujourdHui =
                Calendar.getInstance();

        aujourdHui.set(Calendar.HOUR_OF_DAY, 0);
        aujourdHui.set(Calendar.MINUTE, 0);
        aujourdHui.set(Calendar.SECOND, 0);
        aujourdHui.set(Calendar.MILLISECOND, 0);

        Calendar dateFin =
                Calendar.getInstance();

        dateFin.setTimeInMillis(expiration);

        dateFin.set(Calendar.HOUR_OF_DAY, 0);
        dateFin.set(Calendar.MINUTE, 0);
        dateFin.set(Calendar.SECOND, 0);
        dateFin.set(Calendar.MILLISECOND, 0);

        long difference =
                dateFin.getTimeInMillis()
                        - aujourdHui.getTimeInMillis();

        return Math.round(
                difference / 86400000.0
        );
    }

    // =========================================
    // 15. Formater la date
    // =========================================

    private String formaterDate(long date) {

        SimpleDateFormat format =
                new SimpleDateFormat(
                        "dd/MM/yyyy",
                        Locale.FRANCE
                );

        return format.format(new Date(date));
    }

    // =========================================
    // 16. Actualiser au retour dans l'Activity
    // =========================================

    @Override
    protected void onResume() {
        super.onResume();

        if (dbHelper != null && adapter != null) {
            chargerProduitsSQLite();
        }
    }

    // =========================================
    // 17. Fermer la connexion SQLite
    // =========================================

    @Override
    protected void onDestroy() {

        if (dbHelper != null) {
            dbHelper.close();
        }

        super.onDestroy();
    }
}
