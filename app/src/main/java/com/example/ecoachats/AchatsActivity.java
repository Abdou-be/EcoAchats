/*
 * Projet : EcoAchats
 * Fichier : AchatsActivity.java
 * Description : Gestion de la liste des achats.
 *
 * Responsables :
 * - OUELDHOUIS Yassine
 * - BENFAL Abderrahmane
 * - HESSANI Ahmed
 */
package com.example.ecoachats;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class AchatsActivity extends AppCompatActivity {

    // Déclaration des composants
    EditText editProduit;
    Button btnAjouter, btnSupprimer, btnRetour;
    ListView listProduits;

    // Liste des produits
    ArrayList<String> produits;
    ArrayAdapter<String> adapter;

    // Position du produit sélectionné
    int positionSelectionnee = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_achats);

        // Récupérer les composants XML
        editProduit = findViewById(R.id.editProduit);
        btnAjouter = findViewById(R.id.btnAjouter);
        btnSupprimer = findViewById(R.id.btnSupprimer);
        btnRetour = findViewById(R.id.btnRetour);
        listProduits = findViewById(R.id.listProduits);

        // Initialiser les données fictives
        produits = new ArrayList<>();
        produits.add("Lait");
        produits.add("Pain");
        produits.add("Tomates");

        // Créer l'adaptateur
        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                produits
        );

        // Relier l'adaptateur à la ListView
        listProduits.setAdapter(adapter);

        // Bouton Ajouter
        btnAjouter.setOnClickListener(v -> {

            String nomProduit =
                    editProduit.getText().toString().trim();

            if (nomProduit.isEmpty()) {
                Toast.makeText(
                        this,
                        "Veuillez saisir un produit",
                        Toast.LENGTH_SHORT
                ).show();
            } else {
                produits.add(nomProduit);

                // Actualiser la liste
                adapter.notifyDataSetChanged();

                // Vider le champ
                editProduit.setText("");

                Toast.makeText(
                        this,
                        "Produit ajouté",
                        Toast.LENGTH_SHORT
                ).show();
            }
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

        // Bouton Supprimer
        btnSupprimer.setOnClickListener(v -> {

            if (positionSelectionnee == -1) {
                Toast.makeText(
                        this,
                        "Sélectionnez un produit",
                        Toast.LENGTH_SHORT
                ).show();
            } else {

                produits.remove(positionSelectionnee);

                // Actualiser la liste
                adapter.notifyDataSetChanged();

                // Réinitialiser la sélection
                positionSelectionnee = -1;

                Toast.makeText(
                        this,
                        "Produit supprimé",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        // Bouton Retour
        btnRetour.setOnClickListener(v -> {
            finish();
        });
    }
}
