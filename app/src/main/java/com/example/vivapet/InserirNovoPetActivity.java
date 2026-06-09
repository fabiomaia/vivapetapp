package com.example.vivapet;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.util.Log;

public class InserirNovoPetActivity extends Activity {

    Button btaddpet, btgato, btcachorro;
    EditText nomepet, idadepet, racapet;
    DatabaseHelper dbHelper;
    Intent TelaVerPets;
    int userId;
    String especiePet = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inserir_novo_pet);

        btaddpet = findViewById(R.id.btaddpet);
        btgato = findViewById(R.id.btgato);
        btcachorro = findViewById(R.id.btcachorro);
        nomepet = findViewById(R.id.nomepet);
        idadepet = findViewById(R.id.idadepet);
        racapet = findViewById(R.id.racapet);

        userId = getIntent().getIntExtra("userId", -1);

        if (userId == -1) {
            MostraMensagem("Erro: Usuário inválido. Não foi possível vincular o pet.");
            finish();
            return;
        }

        dbHelper = new DatabaseHelper(this);

        btgato.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                especiePet = "Gato";
            }
        });

        btcachorro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                especiePet = "Cachorro";
            }
        });

        btaddpet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nomePet = nomepet.getText().toString().trim();
                String idadePetStr = idadepet.getText().toString().trim();
                String racaPet = racapet.getText().toString().trim();

                StringBuilder camposVazios = new StringBuilder();

                if (nomePet.isEmpty()) camposVazios.append("Nome do Pet\n");
                if (idadePetStr.isEmpty()) camposVazios.append("Idade\n");
                if (racaPet.isEmpty()) camposVazios.append("Raça\n");
                if (especiePet.isEmpty()) camposVazios.append("Espécie (selecione Gato ou Cachorro)\n");

                if (camposVazios.length() > 0) {
                    MostraMensagem("Por favor, preencha os seguintes campos:\n" + camposVazios.toString());
                    return;
                }

                int idadePet;
                try {
                    idadePet = Integer.parseInt(idadePetStr);
                } catch (NumberFormatException e) {
                    MostraMensagem("Idade inválida! Digite apenas números.");
                    return;
                }

                try {
                    SQLiteDatabase db = dbHelper.getWritableDatabase();

                    ContentValues values = new ContentValues();
                    values.put("nome", nomePet);
                    values.put("idade", idadePet);
                    values.put("raca", racaPet);
                    values.put("especie", especiePet);
                    values.put("user_id", userId);

                    long id = db.insert("pets", null, values);
                    if (id == -1) {
                        MostraMensagem("Erro ao cadastrar pet.");
                    } else {
                        MostraMensagem("Pet cadastrado com sucesso!");
                        listarPetsDoUsuario(userId); // <- Exibe os pets do usuário no Logcat
                    }
                } catch (Exception e) {
                    MostraMensagem("Erro ao cadastrar pet: " + e.toString());
                }
            }
        });
    }

    public void MostraMensagem(String str) {
        AlertDialog.Builder dialogo = new AlertDialog.Builder(InserirNovoPetActivity.this);
        dialogo.setTitle("AVISO");
        dialogo.setMessage(str);
        dialogo.setNeutralButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                if (str.contains("Por favor") || str.contains("Erro")) {
                    dialogInterface.dismiss();
                } else {
                    TelaVerPets = new Intent(InserirNovoPetActivity.this, TelaMeusPetsActivity.class);
                    TelaVerPets.putExtra("userId", userId);
                    startActivity(TelaVerPets);
                    finish();
                }
            }
        });
        dialogo.show();
    }

    private void listarPetsDoUsuario(int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT nome, idade, raca, especie FROM pets WHERE user_id = ?", new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            StringBuilder resultado = new StringBuilder("Pets do usuário " + userId + ":\n");
            do {
                String nome = cursor.getString(cursor.getColumnIndex("nome"));
                int idade = cursor.getInt(cursor.getColumnIndex("idade"));
                String raca = cursor.getString(cursor.getColumnIndex("raca"));
                String especie = cursor.getString(cursor.getColumnIndex("especie"));

                resultado.append("- ").append(nome)
                        .append(" (").append(especie)
                        .append(", ").append(idade).append(" anos")
                        .append(")\n");
            } while (cursor.moveToNext());

            Log.d("PetsUsuario", resultado.toString());
        } else {
            Log.d("PetsUsuario", "Nenhum pet encontrado para o usuário " + userId);
        }

        cursor.close();
    }
}
