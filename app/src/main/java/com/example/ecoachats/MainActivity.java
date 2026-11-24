/*
 * Projet : EcoAchats
 * Fichier : MainActivity.java
 * Description : Gestion de l'écran d'accueil de l'application EcoAchats.
 *
 * Responsables :
 * - OUELDHOUIS Yassine
 * - BENFAL Abderrahmane
 * - HESSANI Ahmed
 */
package com.example.ecoachats;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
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

        // Récupération des boutons depuis le fichier XML
        Button btnAchats = findViewById(R.id.btnAchats);
        Button btnStock = findViewById(R.id.btnStock);
        Button btnAlertes = findViewById(R.id.btnAlertes);
        Button btnGaspillage = findViewById(R.id.btnGaspillage);

        // Navigation vers la liste des achats
        btnAchats.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this, AchatsActivity.class
            );
            startActivity(intent);
        });

        // Navigation vers le stock
        btnStock.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this, StockActivity.class
            );
            startActivity(intent);
        });

        // Navigation vers les alertes
        btnAlertes.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this, AlertesActivity.class
            );
            startActivity(intent);
        });

        // Navigation vers le suivi du gaspillage
        btnGaspillage.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this, GaspillageActivity.class
            );
            startActivity(intent);
        });
    }
}
