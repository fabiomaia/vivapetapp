package com.example.vivapet;

import android.app.Activity;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.app.AlertDialog;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.channels.FileChannel;

public class Cadastrar_Dados_Activity extends Activity {

    public static final String TAG = "Cadastrar_Dados_Activity";

    Button btcriarcadastro;
    EditText CadastroNome, CadastroEmail, CadastroSenha;
    DatabaseHelper dbHelper;
    Intent TelaLoginCadastro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastrar_dados);

        btcriarcadastro = findViewById(R.id.btcriarcadastro);
        CadastroNome = findViewById(R.id.CadastroNome);
        CadastroEmail = findViewById(R.id.CadastroEmail);
        CadastroSenha = findViewById(R.id.CadastroSenha);

        dbHelper = new DatabaseHelper(this);

        Log.d(TAG, "Banco de dados localizado em: " + getDatabasePath("banco_dados.db").getAbsolutePath());

        btcriarcadastro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View arg0) {
                String nome = CadastroNome.getText().toString().trim();
                String email = CadastroEmail.getText().toString().trim();
                String senha = CadastroSenha.getText().toString().trim();

                StringBuilder camposVazios = new StringBuilder();

                if (nome.isEmpty()) camposVazios.append("Nome\n");
                if (email.isEmpty()) camposVazios.append("Email\n");
                if (senha.isEmpty()) camposVazios.append("Senha\n");

                if (camposVazios.length() > 0) {
                    MostraMensagem("Por favor, preencha os seguintes campos:\n" + camposVazios.toString());
                    return;
                }

                SQLiteDatabase db = null;
                try {
                    db = dbHelper.getWritableDatabase();

                    ContentValues values = new ContentValues();
                    values.put("nome", nome);
                    values.put("email", email);
                    values.put("senha", senha);

                    long userId = db.insert("usuarios", null, values);

                    if (userId == -1) {
                        Log.e(TAG, "Erro ao inserir dados no banco.");
                        MostraMensagem("Erro ao cadastrar usuário.");
                    } else {
                        Log.i(TAG, "Cadastro realizado com sucesso. ID do usuário: " + userId);
                        MostraMensagem("Cadastro feito com sucesso!");

                        listarUsuariosCadastrados(db); // Opcional, para Logcat

                        copiarBancoExterno(); // <- AQUI: cópia automática após sucesso
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Erro ao cadastrar usuário: " + e.getMessage());
                    e.printStackTrace();
                    MostraMensagem("Erro ao cadastrar: " + e.toString());
                } finally {
                    if (db != null) {
                        db.close();
                        Log.d(TAG, "Banco de dados fechado.");
                    }
                }
            }
        });
    }

    public void MostraMensagem(String str) {
        AlertDialog.Builder dialogo = new AlertDialog.Builder(Cadastrar_Dados_Activity.this);
        dialogo.setTitle("AVISO");
        dialogo.setMessage(str);

        dialogo.setNeutralButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                if (str.contains("Por favor, preencha os seguintes campos")) {
                    dialogInterface.dismiss();
                } else {
                    TelaLoginCadastro = new Intent(Cadastrar_Dados_Activity.this, LoginCadastroActivity.class);
                    startActivity(TelaLoginCadastro);
                    finish();
                }
            }
        });
        dialogo.show();
    }

    private void listarUsuariosCadastrados(SQLiteDatabase db) {
        Cursor cursor = db.rawQuery("SELECT nome FROM usuarios", null);

        if (cursor.moveToFirst()) {
            Log.d(TAG, "Usuários cadastrados:");
            do {
                Log.d(TAG, "- " + cursor.getString(cursor.getColumnIndex("nome")));
            } while (cursor.moveToNext());
        } else {
            Log.e(TAG, "Nenhum usuário encontrado no banco!");
        }

        cursor.close();
    }

    private void copiarBancoExterno() {
        File dbFile = getDatabasePath("banco_dados.db");
        File destFile = new File(getExternalFilesDir(null), "banco_dados_copia.db");

        try {
            FileChannel src = new FileInputStream(dbFile).getChannel();
            FileChannel dst = new FileOutputStream(destFile).getChannel();
            dst.transferFrom(src, 0, src.size());
            src.close();
            dst.close();
            Log.d(TAG, "Banco copiado para: " + destFile.getAbsolutePath());
        } catch (Exception e) {
            Log.e(TAG, "Erro ao copiar banco: " + e.getMessage());
        }
    }
}
