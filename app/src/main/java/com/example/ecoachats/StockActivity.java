/*
 * Projet : EcoAchats
 * Fichier : StockActivity.java
 * Description : Gestion interactive du stock.
 *
 * Responsables :
 * - OUELDHOUIS Yassine
 * - BENFAL Abderrahmane
 * - HESSANI Ahmed
 */

package com.example.ecoachats;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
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

    // Déclaration des composants
    EditText editNomStock, editQuantiteStock;
    Button btnDateStock, btnAjouterStock, btnRetourStock;
    TextView txtNombreProduits;
    ListView listStock;

    // Liste des produits et adaptateur
    ArrayList<ProduitStock> produitsStock;
    ArrayAdapter<ProduitStock> adapter;

    // Date choisie par l'utilisateur
    Calendar dateSelectionnee = null;

    // Classe représentant un produit en stock
    static class ProduitStock {

        String nom;
        String quantite;
        long dateExpiration;

        ProduitStock(String nom, String quantite,
                     long dateExpiration) {

            this.nom = nom;
            this.quantite = quantite;
            this.dateExpiration = dateExpiration;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stock);

        // Récupération des composants XML
        editNomStock = findViewById(R.id.editNomStock);

// Récupérer le nom transmis depuis AchatsActivity
        String nomRecu = getIntent().getStringExtra("nom_produit");

// Préremplir le champ si un produit a été transmis
        if (nomRecu != null && !nomRecu.isEmpty()) {
            editNomStock.setText(nomRecu);
        }


        editQuantiteStock =
                findViewById(R.id.editQuantiteStock);

        btnDateStock = findViewById(R.id.btnDateStock);
        btnAjouterStock = findViewById(R.id.btnAjouterStock);
        btnRetourStock = findViewById(R.id.btnRetourStock);

        txtNombreProduits =
                findViewById(R.id.txtNombreProduits);

        listStock = findViewById(R.id.listStock);

        // Création de la liste
        produitsStock = new ArrayList<>();

        // Produits fictifs de démonstration
        ajouterExemple("Lait", "2 L", 2);
        ajouterExemple("Yaourt", "6 unités", 5);
        ajouterExemple("Riz", "1 kg", 120);

        // Création de l'ArrayAdapter personnalisé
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

                // Application du Drawable Shape
                carte.setBackgroundResource(
                        R.drawable.fond_carte
                );

                // Légère élévation de la carte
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

                // Ajouter les éléments dans la carte
                carte.addView(txtNom);
                carte.addView(txtQuantite);
                carte.addView(txtDate);
                carte.addView(txtStatut);

                return carte;
            }
        };

        // Relier l'adaptateur à la ListView
        listStock.setAdapter(adapter);
        actualiserNombre();

        // Choisir la date de péremption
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

        // Ajouter un produit au stock
        btnAjouterStock.setOnClickListener(v -> {

            String nom = editNomStock.getText()
                    .toString().trim();

            String quantite = editQuantiteStock.getText()
                    .toString().trim();

            // Vérification des champs
            if (nom.isEmpty() || quantite.isEmpty()
                    || dateSelectionnee == null) {

                Toast.makeText(
                        this,
                        "Remplissez tous les champs",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // Ajouter le nouveau produit
            produitsStock.add(
                    new ProduitStock(
                            nom,
                            quantite,
                            dateSelectionnee.getTimeInMillis()
                    )
            );

            // Actualiser la liste
            adapter.notifyDataSetChanged();
            actualiserNombre();

            // Vider le formulaire
            editNomStock.setText("");
            editQuantiteStock.setText("");
            dateSelectionnee = null;

            btnDateStock.setText(
                    R.string.btn_date_stock
            );

            Toast.makeText(
                    this,
                    "Produit ajouté au stock",
                    Toast.LENGTH_SHORT
            ).show();
        });

        // Clic simple : modifier la quantité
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

                                        if (!nouvelleQuantite.isEmpty()) {

                                            produit.quantite =
                                                    nouvelleQuantite;

                                            adapter.notifyDataSetChanged();

                                            Toast.makeText(
                                                    this,
                                                    "Quantité modifiée",
                                                    Toast.LENGTH_SHORT
                                            ).show();
                                        }
                                    }
                            )
                            .setNegativeButton("Annuler", null)
                            .show();
                }
        );

        // Appui long : supprimer un produit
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

                                        produitsStock.remove(produit);

                                        adapter.notifyDataSetChanged();
                                        actualiserNombre();

                                        Toast.makeText(
                                                this,
                                                "Produit supprimé",
                                                Toast.LENGTH_SHORT
                                        ).show();
                                    }
                            )
                            .setNegativeButton("Annuler", null)
                            .show();

                    return true;
                }
        );

        // Retour à l'accueil
        btnRetourStock.setOnClickListener(v -> finish());
    }

    // Ajouter des produits de démonstration
    private void ajouterExemple(
            String nom, String quantite, int jours) {

        Calendar cal = Calendar.getInstance();

        cal.add(Calendar.DAY_OF_YEAR, jours);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        produitsStock.add(
                new ProduitStock(
                        nom,
                        quantite,
                        cal.getTimeInMillis()
                )
        );
    }

    // Formater la date
    private String formaterDate(long date) {

        SimpleDateFormat format =
                new SimpleDateFormat(
                        "dd/MM/yyyy",
                        Locale.FRANCE
                );

        return format.format(new Date(date));
    }

    // Calculer les jours restants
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

    // Mettre à jour le nombre de produits
    private void actualiserNombre() {

        txtNombreProduits.setText(
                "Produits en stock ("
                        + produitsStock.size() + ")"
        );
    }
}
