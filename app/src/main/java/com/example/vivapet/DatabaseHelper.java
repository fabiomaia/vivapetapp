package com.example.vivapet;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "DatabaseHelper";
    private static final String DATABASE_NAME = "banco_dados.db";
    private static final int DATABASE_VERSION = 1;
    private SQLiteDatabase dbInstance;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.d(TAG, "Criando tabelas do banco de dados...");

        // Cria tabela usuarios
        db.execSQL("CREATE TABLE IF NOT EXISTS usuarios (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "nome TEXT NOT NULL," +
                "email TEXT NOT NULL UNIQUE," +
                "senha TEXT NOT NULL)");

        // Cria tabela pets com ON DELETE CASCADE
        db.execSQL("CREATE TABLE IF NOT EXISTS pets (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "nome TEXT NOT NULL," +
                "idade INTEGER NOT NULL," +
                "raca TEXT NOT NULL," +
                "especie TEXT NOT NULL," +
                "user_id INTEGER NOT NULL," +
                "FOREIGN KEY(user_id) REFERENCES usuarios(id) ON DELETE CASCADE)");

        Log.d(TAG, "Banco de dados criado com sucesso.");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(TAG, "Banco de dados atualizado. Versão antiga: " + oldVersion + ", nova: " + newVersion);

        // Exemplo: adicionando uma nova coluna sem apagar os dados existentes
        try {
            db.execSQL("ALTER TABLE usuarios ADD COLUMN telefone TEXT");
            Log.d(TAG, "Coluna telefone adicionada à tabela usuarios.");
        } catch (Exception e) {
            Log.e(TAG, "Erro ao atualizar banco: " + e.getMessage());
        }
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        Log.d(TAG, "Banco de dados aberto.");

        // Habilita suporte a chaves estrangeiras
        if (!db.isReadOnly()) {
            db.execSQL("PRAGMA foreign_keys=ON;");
            Log.d(TAG, "Suporte a chaves estrangeiras ativado.");
        }
    }

    /**
     * Obtém uma instância do banco de dados para escrita.
     */
    public SQLiteDatabase getDatabase() {
        if (dbInstance == null || !dbInstance.isOpen()) {
            dbInstance = this.getWritableDatabase();
            Log.d(TAG, "Banco de dados aberto para escrita.");
        }
        return dbInstance;
    }

    /**
     * Fecha o banco de dados corretamente.
     */
    public void closeDatabase() {
        if (dbInstance != null && dbInstance.isOpen()) {
            dbInstance.close();
            Log.d(TAG, "Banco de dados fechado.");
        }
    }
}
