
/*
 * Projet : EcoAchats
 * Fichier : MainActivity.java
 * Description : Accueil, navigation, menu d'options
 *               et gestion du cycle de vie Android.
 *
 * Responsables :
 * - OUELDHOUIS Yassine
 * - BENFAL Abderrahmane
 * - HESSANI Ahmed
 */

package com.example.ecoachats;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    // Identifiant utilisé pour filtrer les messages dans Logcat
    private static final String TAG = "EcoAchatsCycle";

    // Création de l'Activity
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Log.d(TAG, "onCreate : création de l'Activity");

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Gestion des marges système Android
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        // Récupération des boutons de l'accueil
        Button btnAchats = findViewById(R.id.btnAchats);
        Button btnStock = findViewById(R.id.btnStock);
        Button btnAlertes = findViewById(R.id.btnAlertes);
        Button btnGaspillage = findViewById(R.id.btnGaspillage);

        // Ouvrir la liste des achats
        btnAchats.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    AchatsActivity.class
            );

            startActivity(intent);
        });

        // Ouvrir le stock
        btnStock.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    StockActivity.class
            );

            startActivity(intent);
        });

        // Ouvrir les alertes de péremption
        btnAlertes.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    AlertesActivity.class
            );

            startActivity(intent);
        });

        // Ouvrir le suivi du gaspillage
        btnGaspillage.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    GaspillageActivity.class
            );

            startActivity(intent);
        });
    }

    // Création du menu d'options
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(
                R.menu.menu_main,
                menu
        );

        return true;
    }

    // Gestion des actions du menu
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {

        int id = item.getItemId();

        // Action 1 : À propos
        if (id == R.id.action_apropos) {

            new AlertDialog.Builder(this)
                    .setTitle("À propos d'EcoAchats")
                    .setMessage(
                            "Projet : EcoAchats\n\n"
                                    + "Gestion des achats et réduction "
                                    + "du gaspillage alimentaire.\n\n"
                                    + "Groupe 9\n\n"
                                    + "Réalisé par :\n"
                                    + "- OUELDHOUIS Yassine\n"
                                    + "- BENFAL Abderrahmane\n"
                                    + "- HESSANI Ahmed"
                    )
                    .setPositiveButton("OK", null)
                    .show();

            return true;
        }

        // Action 2 : Conseils anti-gaspillage
        if (id == R.id.action_conseils) {

            new AlertDialog.Builder(this)
                    .setTitle("Conseils anti-gaspillage")
                    .setMessage(
                            "1. Planifiez vos achats.\n\n"
                                    + "2. Vérifiez les dates de péremption.\n\n"
                                    + "3. Achetez uniquement les quantités "
                                    + "nécessaires.\n\n"
                                    + "4. Consommez d'abord les produits "
                                    + "les plus anciens.\n\n"
                                    + "5. Surveillez régulièrement "
                                    + "votre stock."
                    )
                    .setPositiveButton("Compris", null)
                    .show();

            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // Activity devient visible
    @Override
    protected void onStart() {
        super.onStart();

        Log.d(TAG, "onStart : Activity visible");
    }

    // Activity passe au premier plan
    @Override
    protected void onResume() {
        super.onResume();

        Log.d(TAG, "onResume : Activity active");
    }

    // Activity perd le premier plan
    @Override
    protected void onPause() {
        super.onPause();

        Log.d(TAG, "onPause : Activity en pause");
    }

    // Activity n'est plus visible
    @Override
    protected void onStop() {
        super.onStop();

        Log.d(TAG, "onStop : Activity non visible");
    }

    // Activity est détruite
    @Override
    protected void onDestroy() {
        super.onDestroy();

        Log.d(TAG, "onDestroy : Activity détruite");
    }
}