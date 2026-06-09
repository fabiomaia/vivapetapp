package com.example.vivapet;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

public class LoginCadastroActivity extends Activity {

    Button btacessar;
    Button btcadastro;
    EditText campoemail, camposenha;
    Intent TelaAcesso;
    Intent TelaCadastro;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_cadastro);

        btacessar = findViewById(R.id.btacessar);
        btcadastro = findViewById(R.id.btcadastro);
        campoemail = findViewById(R.id.campoemail);
        camposenha = findViewById(R.id.camposenha);

        // Inicializa helper do banco
        dbHelper = new DatabaseHelper(this);

        btacessar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String email = campoemail.getText().toString().trim();
                String senha = camposenha.getText().toString().trim();

                if (email.isEmpty() || senha.isEmpty()) {
                    MostraMensagem("Por favor, preencha Email e Senha.");
                    return;
                }

                // Verifica se é o usuário Administrador antes de consultar o banco de dados
                if (email.equals("admin") && senha.equals("4321")) {
                    Intent telaAdmin = new Intent(LoginCadastroActivity.this, TelaAdmin.class);
                    startActivity(telaAdmin);
                    finish();
                    return;
                }

                try {
                    SQLiteDatabase db = dbHelper.getReadableDatabase();

                    Cursor cursor = db.rawQuery(
                            "SELECT id FROM usuarios WHERE email = ? AND senha = ?",
                            new String[]{email, senha});

                    if (cursor.moveToFirst()) {
                        int userId = cursor.getInt(0);

                        TelaAcesso = new Intent(LoginCadastroActivity.this, TelaMeusPetsActivity.class);
                        TelaAcesso.putExtra("userId", userId);
                        startActivity(TelaAcesso);
                        finish();
                    } else {
                        MostraMensagem("Email ou senha incorretos!");
                    }

                    cursor.close();

                } catch (Exception e) {
                    MostraMensagem("Erro ao acessar o banco: " + e.toString());
                }
            }
        });

        btcadastro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                TelaCadastro = new Intent(LoginCadastroActivity.this, Cadastrar_Dados_Activity.class);
                startActivity(TelaCadastro);
            }
        });
    }

    @Override
    public void onBackPressed() {
        finishAffinity(); // Fecha o app direto da tela de login se o usuário acabou de deslogar
    }

    public void MostraMensagem(String texto) {
        AlertDialog.Builder dlg = new AlertDialog.Builder(LoginCadastroActivity.this);
        dlg.setTitle("Aviso");
        dlg.setMessage(texto);
        dlg.setNeutralButton("OK", null);
        dlg.show();
    }
}