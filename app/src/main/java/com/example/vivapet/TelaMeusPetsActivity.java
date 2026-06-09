package com.example.vivapet;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.*;
import androidx.activity.ComponentActivity; // Import necessário para o OnBackPressedDispatcher
import androidx.activity.OnBackPressedCallback;

// Alterado de 'Activity' para 'ComponentActivity' para suportar o novo OnBackPressedDispatcher
public class TelaMeusPetsActivity extends ComponentActivity {

    Button btcadastrarpet, btverpets, btperfil;
    TextView txtBemVindoNome;
    Intent TelaVerPets, TelaAddPet;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_meus_pets);

        // ⏬ Inicializando componentes
        btperfil = findViewById(R.id.btperfil);
        btcadastrarpet = findViewById(R.id.btcadastrarpet);
        btverpets = findViewById(R.id.btverpets);
        txtBemVindoNome = findViewById(R.id.txtBemVindoNome);

        // ⏬ Recupera o userId passado
        userId = getIntent().getIntExtra("userId", -1);

        // ⏬ Mostra nome do usuário logado
        exibirNomeUsuario(userId);

        // ⏬ Botão Cadastrar Pet
        btcadastrarpet.setOnClickListener(view -> {
            TelaAddPet = new Intent(TelaMeusPetsActivity.this, InserirNovoPetActivity.class);
            TelaAddPet.putExtra("userId", userId);
            startActivity(TelaAddPet);
        });

        // ⏬ Botão Ver Pets
        btverpets.setOnClickListener(view -> {
            TelaVerPets = new Intent(TelaMeusPetsActivity.this, Banco_Pets_activity.class);
            TelaVerPets.putExtra("userId", userId);
            startActivity(TelaVerPets);
        });

        // ⏬ Botão Perfil
        btperfil.setOnClickListener(view -> {
            Intent intent = new Intent(TelaMeusPetsActivity.this, Meu_Perfil.class);
            intent.putExtra("userId", userId);
            startActivity(intent);
        });

        // 🔁 Intercepta botão "Voltar" do sistema (Padrão Moderno e Seguro)
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                new AlertDialog.Builder(TelaMeusPetsActivity.this)
                        .setTitle("Sair da conta")
                        .setMessage("Deseja sair da sua conta?")
                        .setPositiveButton("Sim", (dialog, which) -> {
                            Intent intent = new Intent(TelaMeusPetsActivity.this, LoginCadastroActivity.class);
                            // 🔥 Modificação das Flags: Limpa totalmente a pilha de telas
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish(); // Fecha a tela atual
                        })
                        .setNegativeButton("Não", null)
                        .show();
            }
        });
        // 1. Mapeia o botão do XML
        Button btCampanhas = findViewById(R.id.btCampanhas);

        // 2. Configura o clique
        btCampanhas.setOnClickListener(view -> {
            // Se você já tiver a cidade do usuário carregada do banco de dados, substitua aqui.
            // Exemplo fictício puxando o endereço do usuário:
            String localizacaoParaPesquisa = "Ceilândia Brasília";

            // Cria a intenção de ir para a tela de campanhas
            Intent intent = new Intent(this, TelaCampanhasActivity.class);

            // Passa a localização como "carona" dentro da Intent
            intent.putExtra("LOCALIZACAO_USER", localizacaoParaPesquisa);

            // Abre a nova tela
            startActivity(intent);
        });
    }

    // 🔁 Mostra nome do usuário no topo (Corrigido)
    private void exibirNomeUsuario(int userId) {
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;

        try {
            cursor = db.query("usuarios", new String[]{"nome"}, "id = ?",
                    new String[]{String.valueOf(userId)}, null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                int indexNome = cursor.getColumnIndex("nome");

                if (indexNome >= 0) {
                    String nome = cursor.getString(indexNome);
                    txtBemVindoNome.setText("Olá, " + nome + "!");
                } else {
                    txtBemVindoNome.setText("Bem-vindo!");
                }
            } else {
                txtBemVindoNome.setText("Bem-vindo!");
            }
        } catch (Exception e) {
            txtBemVindoNome.setText("Bem-vindo!");
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null) {
                db.close();
            }
        }
    }
}