/*
 * Projet : EcoAchats
 * Fichier : AchatsActivity.java
 * Description : Gestion des achats et transfert vers le stock.
 *
 * Responsables :
 * - OUELDHOUIS Yassine
 * - BENFAL Abderrahmane
 * - HESSANI Ahmed
 */

package com.example.ecoachats;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class AchatsActivity extends AppCompatActivity {

    EditText editProduit;

    Button btnAjouter, btnSupprimer;
    Button btnEnvoyerStock, btnRetour;

    ListView listProduits;

    ArrayList<String> produits;
    ArrayAdapter<String> adapter;

    int positionSelectionnee = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_achats);

        // Récupération des composants XML
        editProduit = findViewById(R.id.editProduit);
        btnAjouter = findViewById(R.id.btnAjouter);
        btnSupprimer = findViewById(R.id.btnSupprimer);
        btnEnvoyerStock = findViewById(R.id.btnEnvoyerStock);
        btnRetour = findViewById(R.id.btnRetour);
        listProduits = findViewById(R.id.listProduits);

        // Données fictives
        produits = new ArrayList<>();
        produits.add("Lait");
        produits.add("Pain");
        produits.add("Tomates");

        // Affichage de la liste
        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                produits
        );

        listProduits.setAdapter(adapter);

        // Ajouter un produit
        btnAjouter.setOnClickListener(v -> {

            String nom = editProduit.getText()
                    .toString().trim();

            if (nom.isEmpty()) {
                Toast.makeText(
                        this,
                        "Veuillez saisir un produit",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            produits.add(nom);
            positionSelectionnee = -1;
            adapter.notifyDataSetChanged();
            editProduit.setText("");

            Toast.makeText(
                    this,
                    "Produit ajouté",
                    Toast.LENGTH_SHORT
            ).show();
        });

        // Sélectionner un produit
        listProduits.setOnItemClickListener(
                (parent, view, position, id) -> {

                    positionSelectionnee = position;

                    Toast.makeText(
                            this,
                            "Produit sélectionné : "
                                    + produits.get(position),
                            Toast.LENGTH_SHORT
                    ).show();
                }
        );

        // NOUVEAU : envoyer le produit au stock
        btnEnvoyerStock.setOnClickListener(v -> {

            if (positionSelectionnee == -1) {
                Toast.makeText(
                        this,
                        "Sélectionnez d'abord un produit",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            String produitChoisi =
                    produits.get(positionSelectionnee);

            // Intent explicite vers StockActivity
            Intent intent = new Intent(
                    AchatsActivity.this,
                    StockActivity.class
            );

            // Transmission du nom du produit
            intent.putExtra(
                    "nom_produit",
                    produitChoisi
            );

            // Ouverture de StockActivity
            startActivity(intent);
        });

        // Supprimer un produit sélectionné
        btnSupprimer.setOnClickListener(v -> {

            if (positionSelectionnee == -1) {
                Toast.makeText(
                        this,
                        "Sélectionnez un produit",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            produits.remove(positionSelectionnee);
            positionSelectionnee = -1;

            adapter.notifyDataSetChanged();

            Toast.makeText(
                    this,
                    "Produit supprimé",
                    Toast.LENGTH_SHORT
            ).show();
        });

        // Retour à l'accueil
        btnRetour.setOnClickListener(v -> finish());
    }
}
