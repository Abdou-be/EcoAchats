/*
 * Projet : EcoAchats
 * Fichier : StockActivity.java
 * Description : Gestion interactive du stock avec SQLite.
 *
 * Responsables :
 * - OUELDHOUIS Yassine
 * - BENFAL Abderrahmane
 * - HESSANI Ahmed
 */

package com.example.ecoachats;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class StockActivity extends AppCompatActivity {

    // Composants de l'interface
    private EditText editNomStock, editQuantiteStock;
    private Button btnDateStock, btnAjouterStock, btnRetourStock;
    private TextView txtNombreProduits;
    private ListView listStock;

    // Liste utilisée uniquement pour l'affichage
    private ArrayList<ProduitStock> produitsStock;
    private ArrayAdapter<ProduitStock> adapter;

    // Base de données SQLite
    private DatabaseHelper dbHelper;

    // Date sélectionnée dans le DatePickerDialog
    private Calendar dateSelectionnee = null;

    // Classe représentant un produit en stock
    static class ProduitStock {

        long id;
        String nom;
        String quantite;
        long dateExpiration;

        ProduitStock(long id,
                     String nom,
                     String quantite,
                     long dateExpiration) {

            this.id = id;
            this.nom = nom;
            this.quantite = quantite;
            this.dateExpiration = dateExpiration;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_stock);

        // =====================================
        // 1. Récupération des composants XML
        // =====================================

        editNomStock = findViewById(R.id.editNomStock);

        editQuantiteStock =
                findViewById(R.id.editQuantiteStock);

        btnDateStock = findViewById(R.id.btnDateStock);
        btnAjouterStock = findViewById(R.id.btnAjouterStock);
        btnRetourStock = findViewById(R.id.btnRetourStock);

        txtNombreProduits =
                findViewById(R.id.txtNombreProduits);

        listStock = findViewById(R.id.listStock);

        // =====================================
        // 2. Récupérer le produit depuis Achats
        // =====================================

        String nomRecu = getIntent()
                .getStringExtra("nom_produit");

        if (nomRecu != null && !nomRecu.isEmpty()) {
            editNomStock.setText(nomRecu);
        }

        // =====================================
        // 3. Initialisation de SQLite
        // =====================================

        dbHelper = new DatabaseHelper(this);

        // ArrayList utilisée pour afficher les données
        // récupérées depuis SQLite
        produitsStock = new ArrayList<>();

        // =====================================
        // 4. Adaptateur personnalisé des cartes
        // =====================================

        adapter = new ArrayAdapter<ProduitStock>(
                this,
                android.R.layout.simple_list_item_1,
                produitsStock
        ) {

            @Override
            public View getView(int position,
                                View convertView,
                                ViewGroup parent) {

                ProduitStock produit = getItem(position);

                // Création de la carte
                LinearLayout carte =
                        new LinearLayout(StockActivity.this);

                carte.setOrientation(LinearLayout.VERTICAL);
                carte.setPadding(18, 14, 18, 14);

                // Design existant conservé
                carte.setBackgroundResource(
                        R.drawable.fond_carte
                );

                carte.setElevation(3);

                // Nom du produit
                TextView txtNom =
                        new TextView(StockActivity.this);

                txtNom.setText(produit.nom);
                txtNom.setTextSize(18);
                txtNom.setTypeface(null, Typeface.BOLD);
                txtNom.setTextColor(
                        Color.rgb(46, 125, 50)
                );

                // Quantité
                TextView txtQuantite =
                        new TextView(StockActivity.this);

                txtQuantite.setText(
                        "Quantité : " + produit.quantite
                );

                txtQuantite.setTextSize(14);
                txtQuantite.setTextColor(Color.DKGRAY);

                // Date de péremption
                TextView txtDate =
                        new TextView(StockActivity.this);

                txtDate.setText(
                        "Expiration : " +
                                formaterDate(produit.dateExpiration)
                );

                txtDate.setTextSize(14);
                txtDate.setTextColor(Color.DKGRAY);

                // Statut du produit
                TextView txtStatut =
                        new TextView(StockActivity.this);

                long jours = joursRestants(
                        produit.dateExpiration
                );

                if (jours < 0) {

                    txtStatut.setText("PÉRIMÉ");
                    txtStatut.setTextColor(Color.RED);

                } else if (jours <= 3) {

                    txtStatut.setText(
                            "À consommer rapidement"
                    );

                    txtStatut.setTextColor(
                            Color.rgb(230, 120, 0)
                    );

                } else {

                    txtStatut.setText("Disponible");
                    txtStatut.setTextColor(
                            Color.rgb(46, 125, 50)
                    );
                }

                txtStatut.setTypeface(null, Typeface.BOLD);
                txtStatut.setTextSize(13);

                // Ajout des informations dans la carte
                carte.addView(txtNom);
                carte.addView(txtQuantite);
                carte.addView(txtDate);
                carte.addView(txtStatut);

                return carte;
            }
        };

        listStock.setAdapter(adapter);

        // =====================================
        // 5. Afficher les données SQLite
        // =====================================

        chargerStock();

        // =====================================
        // 6. Choisir la date de péremption
        // =====================================

        btnDateStock.setOnClickListener(v -> {

            Calendar calendrier = Calendar.getInstance();

            DatePickerDialog dialogue =
                    new DatePickerDialog(
                            StockActivity.this,
                            (view, annee, mois, jour) -> {

                                dateSelectionnee =
                                        Calendar.getInstance();

                                dateSelectionnee.set(
                                        annee, mois, jour,
                                        0, 0, 0
                                );

                                dateSelectionnee.set(
                                        Calendar.MILLISECOND, 0
                                );

                                btnDateStock.setText(
                                        "Expiration : " +
                                                formaterDate(
                                                        dateSelectionnee
                                                                .getTimeInMillis()
                                                )
                                );
                            },
                            calendrier.get(Calendar.YEAR),
                            calendrier.get(Calendar.MONTH),
                            calendrier.get(Calendar.DAY_OF_MONTH)
                    );

            dialogue.show();
        });

        // =====================================
        // 7. Ajouter un produit dans SQLite
        // =====================================

        btnAjouterStock.setOnClickListener(v -> {

            String nom = editNomStock.getText()
                    .toString()
                    .trim();

            String quantite = editQuantiteStock.getText()
                    .toString()
                    .trim();

            if (nom.isEmpty() ||
                    quantite.isEmpty() ||
                    dateSelectionnee == null) {

                Toast.makeText(
                        this,
                        "Remplissez tous les champs",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // Enregistrement dans SQLite
            long resultat = dbHelper.ajouterStock(
                    nom,
                    quantite,
                    dateSelectionnee.getTimeInMillis()
            );

            if (resultat != -1) {

                // Recharger les produits depuis SQLite
                chargerStock();

                // Réinitialiser le formulaire
                editNomStock.setText("");
                editQuantiteStock.setText("");
                dateSelectionnee = null;

                btnDateStock.setText(
                        R.string.btn_date_stock
                );

                Toast.makeText(
                        this,
                        "Produit enregistré dans SQLite",
                        Toast.LENGTH_SHORT
                ).show();

            } else {

                Toast.makeText(
                        this,
                        "Erreur lors de l'ajout",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        // =====================================
        // 8. Clic simple : modifier la quantité
        // =====================================

        listStock.setOnItemClickListener(
                (parent, view, position, id) -> {

                    ProduitStock produit =
                            produitsStock.get(position);

                    EditText champ = new EditText(this);

                    champ.setSingleLine(true);
                    champ.setText(produit.quantite);
                    champ.setSelectAllOnFocus(true);

                    LinearLayout conteneur =
                            new LinearLayout(this);

                    conteneur.setPadding(40, 10, 40, 10);
                    conteneur.addView(champ);

                    new AlertDialog.Builder(this)
                            .setTitle("Modifier la quantité")
                            .setMessage(produit.nom)
                            .setView(conteneur)
                            .setPositiveButton(
                                    "Enregistrer",
                                    (dialog, which) -> {

                                        String nouvelleQuantite =
                                                champ.getText()
                                                        .toString()
                                                        .trim();

                                        if (nouvelleQuantite.isEmpty()) {

                                            Toast.makeText(
                                                    this,
                                                    "Quantité vide",
                                                    Toast.LENGTH_SHORT
                                            ).show();

                                            return;
                                        }

                                        int resultat =
                                                dbHelper.modifierQuantiteStock(
                                                        produit.id,
                                                        nouvelleQuantite
                                                );

                                        if (resultat > 0) {

                                            chargerStock();

                                            Toast.makeText(
                                                    this,
                                                    "Quantité modifiée dans SQLite",
                                                    Toast.LENGTH_SHORT
                                            ).show();

                                        } else {

                                            Toast.makeText(
                                                    this,
                                                    "Modification impossible",
                                                    Toast.LENGTH_SHORT
                                            ).show();
                                        }
                                    }
                            )
                            .setNegativeButton("Annuler", null)
                            .show();
                }
        );

        // =====================================
        // 9. Appui long : supprimer un produit
        // =====================================

        listStock.setOnItemLongClickListener(
                (parent, view, position, id) -> {

                    ProduitStock produit =
                            produitsStock.get(position);

                    new AlertDialog.Builder(this)
                            .setTitle("Supprimer le produit")
                            .setMessage(
                                    "Voulez-vous supprimer "
                                            + produit.nom + " ?"
                            )
                            .setPositiveButton(
                                    "Supprimer",
                                    (dialog, which) -> {

                                        int resultat =
                                                dbHelper.supprimerStock(
                                                        produit.id
                                                );

                                        if (resultat > 0) {

                                            chargerStock();

                                            Toast.makeText(
                                                    this,
                                                    "Produit supprimé de SQLite",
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

                    return true;
                }
        );

        // =====================================
        // 10. Retour à l'accueil
        // =====================================

        btnRetourStock.setOnClickListener(v -> finish());
    }

    // =========================================
    // 11. Charger le stock depuis SQLite
    // =========================================

    private void chargerStock() {

        produitsStock.clear();

        Cursor cursor = dbHelper.afficherStock();

        try {

            int indexId =
                    cursor.getColumnIndexOrThrow("_id");

            int indexNom =
                    cursor.getColumnIndexOrThrow("nom");

            int indexQuantite =
                    cursor.getColumnIndexOrThrow("quantite");

            int indexDate =
                    cursor.getColumnIndexOrThrow(
                            "date_expiration"
                    );

            while (cursor.moveToNext()) {

                long id = cursor.getLong(indexId);

                String nom =
                        cursor.getString(indexNom);

                String quantite =
                        cursor.getString(indexQuantite);

                long dateExpiration = Long.parseLong(
                        cursor.getString(indexDate)
                );

                produitsStock.add(
                        new ProduitStock(
                                id,
                                nom,
                                quantite,
                                dateExpiration
                        )
                );
            }

        } finally {
            cursor.close();
        }

        adapter.notifyDataSetChanged();
        actualiserNombre();
    }

    // =========================================
    // 12. Formater la date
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
    // 13. Calculer les jours restants
    // =========================================

    private long joursRestants(long dateExpiration) {

        Calendar aujourdHui = Calendar.getInstance();

        aujourdHui.set(Calendar.HOUR_OF_DAY, 0);
        aujourdHui.set(Calendar.MINUTE, 0);
        aujourdHui.set(Calendar.SECOND, 0);
        aujourdHui.set(Calendar.MILLISECOND, 0);

        Calendar expiration = Calendar.getInstance();
        expiration.setTimeInMillis(dateExpiration);

        expiration.set(Calendar.HOUR_OF_DAY, 0);
        expiration.set(Calendar.MINUTE, 0);
        expiration.set(Calendar.SECOND, 0);
        expiration.set(Calendar.MILLISECOND, 0);

        long difference =
                expiration.getTimeInMillis()
                        - aujourdHui.getTimeInMillis();

        return Math.round(difference / 86400000.0);
    }

    // =========================================
    // 14. Actualiser le nombre de produits
    // =========================================

    private void actualiserNombre() {

        txtNombreProduits.setText(
                "Produits en stock ("
                        + produitsStock.size() + ")"
        );
    }

    // =========================================
    // 15. Actualiser après retour à l'écran
    // =========================================

    @Override
    protected void onResume() {
        super.onResume();

        if (dbHelper != null && adapter != null) {
            chargerStock();
        }
    }

    // =========================================
    // 16. Fermer la connexion SQLite
    // =========================================

    @Override
    protected void onDestroy() {

        if (dbHelper != null) {
            dbHelper.close();
        }

        super.onDestroy();
    }
}
