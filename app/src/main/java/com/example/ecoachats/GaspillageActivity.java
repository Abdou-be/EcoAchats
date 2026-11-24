/*
 * Projet : EcoAchats
 * Fichier : GaspillageActivity.java
 * Description : Enregistrement et suivi du gaspillage alimentaire.
 *
 * Responsables :
 * - OUELDHOUIS Yassine
 * - BENFAL Abderrahmane
 * - HESSANI Ahmed
 */
package com.example.ecoachats;

import android.app.AlertDialog;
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
    EditText editNomGaspillage, editQuantiteGaspillage;
    Spinner spinnerRaison;
    Button btnAjouterGaspillage, btnRetourGaspillage;
    TextView txtBilanGaspillage, txtConseilGaspillage;
    ListView listGaspillage;

    // Liste et adaptateur
    ArrayList<ProduitGaspille> produitsGaspilles;
    ArrayAdapter<ProduitGaspille> adapter;

    // Classe représentant un gaspillage
    static class ProduitGaspille {

        String nom;
        String quantite;
        String raison;
        long date;

        ProduitGaspille(String nom, String quantite,
                        String raison, long date) {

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

        // Récupérer les composants du XML
        editNomGaspillage =
                findViewById(R.id.editNomGaspillage);

        editQuantiteGaspillage =
                findViewById(R.id.editQuantiteGaspillage);

        spinnerRaison =
                findViewById(R.id.spinnerRaison);

        btnAjouterGaspillage =
                findViewById(R.id.btnAjouterGaspillage);

        btnRetourGaspillage =
                findViewById(R.id.btnRetourGaspillage);

        txtBilanGaspillage =
                findViewById(R.id.txtBilanGaspillage);

        txtConseilGaspillage =
                findViewById(R.id.txtConseilGaspillage);

        listGaspillage =
                findViewById(R.id.listGaspillage);

        // Les différentes raisons du gaspillage
        String[] raisons = {
                "Date de péremption dépassée",
                "Produit abîmé",
                "Quantité excessive",
                "Restes non consommés",
                "Autre raison"
        };

        // Adapter pour le Spinner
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

        // Initialisation de la liste
        produitsGaspilles = new ArrayList<>();

        // Données fictives pour tester l'application
        produitsGaspilles.add(
                new ProduitGaspille(
                        "Pain",
                        "2 unités",
                        "Restes non consommés",
                        System.currentTimeMillis()
                )
        );

        produitsGaspilles.add(
                new ProduitGaspille(
                        "Tomates",
                        "500 g",
                        "Produit abîmé",
                        System.currentTimeMillis()
                )
        );

        // Adapter personnalisé : affichage en cartes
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

                // Conteneur de la carte
                LinearLayout carte =
                        new LinearLayout(
                                GaspillageActivity.this
                        );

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
                        new TextView(
                                GaspillageActivity.this
                        );

                txtNom.setText(produit.nom);
                txtNom.setTextSize(18);
                txtNom.setTypeface(
                        null,
                        Typeface.BOLD
                );
                txtNom.setTextColor(
                        Color.rgb(46, 125, 50)
                );

                // Quantité
                TextView txtQuantite =
                        new TextView(
                                GaspillageActivity.this
                        );

                txtQuantite.setText(
                        "Quantité gaspillée : "
                                + produit.quantite
                );

                txtQuantite.setTextSize(14);
                txtQuantite.setTextColor(Color.DKGRAY);

                // Raison
                TextView txtRaison =
                        new TextView(
                                GaspillageActivity.this
                        );

                txtRaison.setText(
                        "Raison : " + produit.raison
                );

                txtRaison.setTextSize(14);
                txtRaison.setTextColor(
                        Color.rgb(210, 100, 25)
                );

                // Date d'enregistrement
                TextView txtDate =
                        new TextView(
                                GaspillageActivity.this
                        );

                txtDate.setText(
                        "Enregistré le : "
                                + formaterDate(produit.date)
                );

                txtDate.setTextSize(12);
                txtDate.setTextColor(Color.GRAY);

                // Ajouter les éléments à la carte
                carte.addView(txtNom);
                carte.addView(txtQuantite);
                carte.addView(txtRaison);
                carte.addView(txtDate);

                return carte;
            }
        };

        listGaspillage.setAdapter(adapter);
        actualiserBilan();

        // Ajouter un produit gaspillé
        btnAjouterGaspillage.setOnClickListener(v -> {

            String nom = editNomGaspillage
                    .getText().toString().trim();

            String quantite = editQuantiteGaspillage
                    .getText().toString().trim();

            String raison = spinnerRaison
                    .getSelectedItem().toString();

            // Vérification des champs
            if (nom.isEmpty() || quantite.isEmpty()) {

                Toast.makeText(
                        this,
                        "Veuillez remplir tous les champs",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // Créer le produit gaspillé
            ProduitGaspille nouveauProduit =
                    new ProduitGaspille(
                            nom,
                            quantite,
                            raison,
                            System.currentTimeMillis()
                    );

            // Ajouter à l'ArrayList
            produitsGaspilles.add(nouveauProduit);

            // Actualiser l'affichage
            adapter.notifyDataSetChanged();
            actualiserBilan();

            // Réinitialiser le formulaire
            editNomGaspillage.setText("");
            editQuantiteGaspillage.setText("");
            spinnerRaison.setSelection(0);

            Toast.makeText(
                    this,
                    "Gaspillage enregistré",
                    Toast.LENGTH_SHORT
            ).show();
        });

        // Clic sur une carte : PopupMenu
        listGaspillage.setOnItemClickListener(
                (parent, view, position, id) -> {

                    ProduitGaspille produit =
                            produitsGaspilles.get(position);

                    PopupMenu menu = new PopupMenu(
                            GaspillageActivity.this,
                            view
                    );

                    // Ajouter deux actions au menu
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

        // Retour à l'accueil
        btnRetourGaspillage.setOnClickListener(
                v -> finish()
        );
    }

    // Afficher les détails du gaspillage
    private void afficherDetails(ProduitGaspille produit) {

        String message =
                "Quantité : " + produit.quantite
                        + "\nRaison : " + produit.raison
                        + "\nDate : "
                        + formaterDate(produit.date);

        new AlertDialog.Builder(this)
                .setTitle(produit.nom)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    // Demander confirmation avant suppression
    private void confirmerSuppression(
            ProduitGaspille produit) {

        new AlertDialog.Builder(this)
                .setTitle("Supprimer un enregistrement")
                .setMessage(
                        "Voulez-vous supprimer "
                                + produit.nom
                                + " de l'historique ?"
                )
                .setPositiveButton(
                        "Supprimer",
                        (dialog, which) -> {

                            produitsGaspilles.remove(produit);

                            adapter.notifyDataSetChanged();
                            actualiserBilan();

                            Toast.makeText(
                                    this,
                                    "Enregistrement supprimé",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                )
                .setNegativeButton("Annuler", null)
                .show();
    }

    // Actualiser le bilan du gaspillage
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
                "Enregistrements de gaspillage : "
                        + total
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

    // Formater la date d'enregistrement
    private String formaterDate(long date) {

        SimpleDateFormat format =
                new SimpleDateFormat(
                        "dd/MM/yyyy",
                        Locale.FRANCE
                );

        return format.format(new Date(date));
    }
}
