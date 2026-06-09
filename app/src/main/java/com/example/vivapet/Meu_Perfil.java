package com.example.vivapet;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class Meu_Perfil extends AppCompatActivity {

    Button btEditPerfil, btExcluirUsuario, btVoltarTela;
    TextView perfilNome, perfilEmail, perfilSenha;
    SQLiteDatabase db;
    DatabaseHelper dbHelper;
    int userId;

    Intent TelaCadastro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meu_perfil);

        perfilNome = findViewById(R.id.perfilNome);
        perfilEmail = findViewById(R.id.perfilEmail);
        perfilSenha = findViewById(R.id.perfilSenha);
        btEditPerfil = findViewById(R.id.btEditPerfil);
        btExcluirUsuario = findViewById(R.id.btExcluirUsuario);
        btVoltarTela = findViewById(R.id.btVoltarTela);

        userId = getIntent().getIntExtra("userId", -1);

        dbHelper = new DatabaseHelper(this);
        db = dbHelper.getWritableDatabase();

        carregarDadosUsuario();

        btEditPerfil.setOnClickListener(v -> abrirDialogoEdicao());

        btExcluirUsuario.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Confirmar Exclusão")
                    .setMessage("Tem certeza que deseja excluir o usuário e todos os pets vinculados?")
                    .setPositiveButton("Sim", (dialog, which) -> {
                        // Neste bloco é feito a exclusão do usuário e todos os pets ligados a ele no Banco de Dados
                        db.delete("pets", "user_id = ?", new String[]{String.valueOf(userId)});
                        db.delete("usuarios", "id = ?", new String[]{String.valueOf(userId)});
                        Toast.makeText(this, "Usuário e pets excluídos com sucesso!", Toast.LENGTH_SHORT).show();
                        // Após a exclusão, volta a tela inicial para login/cadastro
                        TelaCadastro = new Intent(Meu_Perfil.this, LoginCadastroActivity.class);
                        startActivity(TelaCadastro);
                        finish();
                    })
                    .setNegativeButton("Não", null)
                    .show();
        });

        btVoltarTela.setOnClickListener(v -> {
            Intent intent = new Intent(Meu_Perfil.this, TelaMeusPetsActivity.class);
            intent.putExtra("userId", userId);
            startActivity(intent);
            finish();
        });
    }

    @SuppressLint("Range")
    private void carregarDadosUsuario() {
        Cursor c = db.query("usuarios", new String[]{"nome", "email", "senha"},
                "id = ?", new String[]{String.valueOf(userId)}, null, null, null);

        if (c.moveToFirst()) {
            perfilNome.setText(c.getString(c.getColumnIndex("nome")));
            perfilEmail.setText(c.getString(c.getColumnIndex("email")));
            perfilSenha.setText(c.getString(c.getColumnIndex("senha")));
        }
        c.close();
    }

    private void abrirDialogoEdicao() {
        View layout = LayoutInflater.from(this).inflate(R.layout.dialog_editar_usuario, null);
        EditText edtNome = layout.findViewById(R.id.edtNome);
        EditText edtEmail = layout.findViewById(R.id.edtEmail);
        EditText edtSenha = layout.findViewById(R.id.edtSenha);

        edtNome.setText(perfilNome.getText().toString());
        edtEmail.setText(perfilEmail.getText().toString());
        edtSenha.setText(perfilSenha.getText().toString());

        new AlertDialog.Builder(this)
                .setTitle("Editar Perfil")
                .setView(layout)
                .setPositiveButton("Salvar", (dialog, which) -> {
                    String novoNome = edtNome.getText().toString().trim();
                    String novoEmail = edtEmail.getText().toString().trim();
                    String novaSenha = edtSenha.getText().toString().trim();

                    StringBuilder alteracoes = new StringBuilder();
                    if (!novoNome.equals(perfilNome.getText().toString())) alteracoes.append("nome");
                    if (!novoEmail.equals(perfilEmail.getText().toString())) {
                        if (alteracoes.length() > 0) alteracoes.append(", ");
                        alteracoes.append("email");
                    }
                    if (!novaSenha.equals(perfilSenha.getText().toString())) {
                        if (alteracoes.length() > 0) alteracoes.append(", ");
                        alteracoes.append("senha");
                    }

                    if (alteracoes.length() == 0) {
                        Toast.makeText(this, "Nenhuma alteração feita.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    new AlertDialog.Builder(this)
                            .setTitle("Confirmar Alterações")
                            .setMessage("Você tem certeza que deseja alterar " + alteracoes + "?")
                            .setPositiveButton("Sim", (d, w) -> {
                                ContentValues valores = new ContentValues();
                                valores.put("nome", novoNome);
                                valores.put("email", novoEmail);
                                valores.put("senha", novaSenha);

                                db.update("usuarios", valores, "id = ?", new String[]{String.valueOf(userId)});
                                Toast.makeText(this, "Dados alterados com sucesso!", Toast.LENGTH_SHORT).show();
                                carregarDadosUsuario();
                            })
                            .setNegativeButton("Cancelar", null)
                            .show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
