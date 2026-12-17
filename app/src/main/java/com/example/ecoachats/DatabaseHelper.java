
/*
 * Projet : EcoAchats
 * Fichier : DatabaseHelper.java
 * Description : Création et gestion de la base SQLite.
 *
 * Responsables :
 * - OUELDHOUIS Yassine
 * - BENFAL Abderrahmane
 * - HESSANI Ahmed
 */

package com.example.ecoachats;

import android.content.Context;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // ========================================
    // 1. CONFIGURATION DE LA BASE
    // ========================================

    private static final String DB_NAME = "ecoachats.db";
    private static final int DB_VERSION = 2;

    // Noms des tables
    public static final String TABLE_ACHATS = "achats";
    public static final String TABLE_STOCK = "stock";
    public static final String TABLE_GASPILLAGE = "gaspillage";

    // Constructeur
    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // ========================================
    // 2. CREATION DES TABLES
    // ========================================

    @Override
    public void onCreate(SQLiteDatabase db) {

        // Table 1 : Liste des achats
        String sqlAchats =
                "CREATE TABLE " + TABLE_ACHATS + " (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "nom TEXT NOT NULL" +
                        ")";

        db.execSQL(sqlAchats);

        // Table 2 : Produits en stock
        String sqlStock =
                "CREATE TABLE " + TABLE_STOCK + " (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "nom TEXT NOT NULL, " +
                        "quantite TEXT NOT NULL, " +
                        "date_expiration TEXT NOT NULL" +
                        ")";

        db.execSQL(sqlStock);

        // Table 3 : Gaspillage alimentaire
        String sqlGaspillage =
                "CREATE TABLE " + TABLE_GASPILLAGE + " (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "nom TEXT NOT NULL, " +
                        "quantite TEXT NOT NULL, " +
                        "raison TEXT NOT NULL, " +
                        "date_enregistrement TEXT NOT NULL" +
                        ")";

        db.execSQL(sqlGaspillage);
    }

    // ========================================
    // 3. MISE A JOUR DE LA BASE
    // ========================================

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion,
                          int newVersion) {

        // Migration version 1 vers version 2
        if (oldVersion < 2) {

            db.execSQL(
                    "ALTER TABLE " + TABLE_GASPILLAGE +
                            " ADD COLUMN date_enregistrement " +
                            "TEXT NOT NULL DEFAULT '0'"
            );
        }
    }

    // ========================================
    // 4. CRUD : TABLE ACHATS
    // ========================================

    // Ajouter un produit dans les achats
    public long ajouterAchat(String nom) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("nom", nom);

        return db.insert(TABLE_ACHATS, null, values);
    }

    // Afficher tous les produits des achats
    public Cursor afficherAchats() {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT id AS _id, nom FROM " +
                        TABLE_ACHATS +
                        " ORDER BY id DESC",
                null
        );
    }

    // Modifier le nom d'un produit
    public int modifierAchat(long id, String nouveauNom) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("nom", nouveauNom);

        return db.update(
                TABLE_ACHATS,
                values,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    // Supprimer un produit des achats
    public int supprimerAchat(long id) {

        SQLiteDatabase db = getWritableDatabase();

        return db.delete(
                TABLE_ACHATS,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    // ========================================
    // 5. CRUD : TABLE STOCK
    // ========================================

    // Ajouter un produit au stock
    public long ajouterStock(String nom,
                             String quantite,
                             long dateExpiration) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("nom", nom);
        values.put("quantite", quantite);

        // Date enregistrée en millisecondes
        // sous forme de texte
        values.put(
                "date_expiration",
                String.valueOf(dateExpiration)
        );

        return db.insert(TABLE_STOCK, null, values);
    }

    // Afficher les produits du stock
    public Cursor afficherStock() {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT id AS _id, nom, quantite, " +
                        "date_expiration FROM " +
                        TABLE_STOCK +
                        " ORDER BY id DESC",
                null
        );
    }

    // Modifier la quantité d'un produit
    public int modifierQuantiteStock(
            long id,
            String nouvelleQuantite) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(
                "quantite",
                nouvelleQuantite
        );

        return db.update(
                TABLE_STOCK,
                values,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    // Supprimer un produit du stock
    public int supprimerStock(long id) {

        SQLiteDatabase db = getWritableDatabase();

        return db.delete(
                TABLE_STOCK,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    // ========================================
    // 6. CRUD : TABLE GASPILLAGE
    // ========================================

    // Ajouter un enregistrement de gaspillage
    public long ajouterGaspillage(
            String nom,
            String quantite,
            String raison,
            long date) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("nom", nom);
        values.put("quantite", quantite);
        values.put("raison", raison);

        values.put(
                "date_enregistrement",
                String.valueOf(date)
        );

        return db.insert(
                TABLE_GASPILLAGE,
                null,
                values
        );
    }

    // Afficher l'historique du gaspillage
    public Cursor afficherGaspillage() {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT id AS _id, nom, quantite, " +
                        "raison, date_enregistrement FROM " +
                        TABLE_GASPILLAGE +
                        " ORDER BY id DESC",
                null
        );
    }

    // Supprimer un enregistrement de gaspillage
    public int supprimerGaspillage(long id) {

        SQLiteDatabase db = getWritableDatabase();

        return db.delete(
                TABLE_GASPILLAGE,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }
}
