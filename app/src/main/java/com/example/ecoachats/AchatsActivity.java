/*
 * Projet : EcoAchats
 * Fichier : AchatsActivity.java
 * Description : Gestion des achats avec SQLite
 *               et transfert des produits vers le stock.
 *
 * Responsables :
 * - OUELDHOUIS Yassine
 * - BENFAL Abderrahmane
 * - HESSANI Ahmed
 */

package com.example.ecoachats;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AchatsActivity extends AppCompatActivity {

    // Composants de l'interface
    private EditText editProduit;

    private Button btnAjouter, btnSupprimer;
    private Button btnEnvoyerStock, btnRetour;

    private ListView listProduits;

    // Base de données
    private DatabaseHelper dbHelper;

    // Affichage des données SQLite
    private SimpleCursorAdapter adapter;

    // Produit sélectionné
    private long idSelectionne = -1;
    private String nomSelectionne = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_achats);

        // 1. Récupération des composants XML
        editProduit = findViewById(R.id.editProduit);
        btnAjouter = findViewById(R.id.btnAjouter);
        btnSupprimer = findViewById(R.id.btnSupprimer);
        btnEnvoyerStock = findViewById(R.id.btnEnvoyerStock);
        btnRetour = findViewById(R.id.btnRetour);
        listProduits = findViewById(R.id.listProduits);

        // 2. Initialisation de SQLite
        dbHelper = new DatabaseHelper(this);

        // 3. Affichage des achats enregistrés
        afficherListe();

        // 4. Ajouter un produit dans SQLite
        btnAjouter.setOnClickListener(v -> {

            String nom = editProduit.getText()
                    .toString()
                    .trim();

            if (nom.isEmpty()) {
                Toast.makeText(
                        this,
                        "Veuillez saisir un produit",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            long resultat = dbHelper.ajouterAchat(nom);

            if (resultat != -1) {

                editProduit.setText("");

                afficherListe();

                Toast.makeText(
                        this,
                        "Produit ajouté dans SQLite",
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

        // 5. Sélectionner un produit
        listProduits.setOnItemClickListener(
                (parent, view, position, id) -> {

                    idSelectionne = id;

                    Cursor element = (Cursor)
                            parent.getItemAtPosition(position);

                    int indexNom = element.getColumnIndexOrThrow(
                            "nom"
                    );

                    nomSelectionne = element.getString(indexNom);

                    Toast.makeText(
                            this,
                            "Produit sélectionné : " + nomSelectionne,
                            Toast.LENGTH_SHORT
                    ).show();
                }
        );

        // 6. Envoyer le produit sélectionné vers le stock
        btnEnvoyerStock.setOnClickListener(v -> {

            if (idSelectionne == -1 || nomSelectionne == null) {

                Toast.makeText(
                        this,
                        "Sélectionnez d'abord un produit",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // Intent explicite vers StockActivity
            Intent intent = new Intent(
                    AchatsActivity.this,
                    StockActivity.class
            );

            // Transmission du nom du produit
            intent.putExtra("nom_produit", nomSelectionne);

            // Ouverture de StockActivity
            startActivity(intent);
        });

        // 7. Supprimer le produit sélectionné
        btnSupprimer.setOnClickListener(v -> {

            if (idSelectionne == -1) {

                Toast.makeText(
                        this,
                        "Sélectionnez un produit",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            int resultat = dbHelper.supprimerAchat(idSelectionne);

            if (resultat > 0) {

                afficherListe();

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
        });

        // 8. Retour à l'accueil
        btnRetour.setOnClickListener(v -> finish());
    }

    // 9. Afficher les achats depuis SQLite
    private void afficherListe() {

        Cursor nouveauCursor = dbHelper.afficherAchats();

        if (adapter == null) {

            String[] from = {"nom"};
            int[] to = {R.id.txtNomAchat};

            adapter = new SimpleCursorAdapter(
                    this,
                    R.layout.item_achat,
                    nouveauCursor,
                    from,
                    to,
                    0
            );

            listProduits.setAdapter(adapter);

        } else {

            Cursor ancienCursor = adapter.swapCursor(
                    nouveauCursor
            );

            if (ancienCursor != null) {
                ancienCursor.close();
            }
        }

        // Réinitialiser la sélection
        idSelectionne = -1;
        nomSelectionne = null;
    }

    // 10. Actualiser la liste au retour sur l'écran
    @Override
    protected void onResume() {
        super.onResume();

        if (dbHelper != null) {
            afficherListe();
        }
    }

    // 11. Libérer les ressources SQLite
    @Override
    protected void onDestroy() {

        if (adapter != null) {

            Cursor ancienCursor = adapter.swapCursor(null);

            if (ancienCursor != null) {
                ancienCursor.close();
            }
        }

        if (dbHelper != null) {
            dbHelper.close();
        }

        super.onDestroy();
    }
}
