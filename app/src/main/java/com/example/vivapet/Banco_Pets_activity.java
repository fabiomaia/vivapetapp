package com.example.vivapet;

import android.app.Activity;
import android.os.Bundle;
import android.app.AlertDialog;
import android.database.sqlite.SQLiteDatabase;
import android.database.Cursor;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.util.Log;
import android.content.Intent;
import android.widget.Toast;
import android.view.LayoutInflater;
import android.widget.EditText;
import android.content.ContentValues;

public class Banco_Pets_activity extends Activity {

    TextView txtnome, txtidade, txtraca;
    Button btvacinas, btEditPet, btExcluirPet;
    SQLiteDatabase db;
    DatabaseHelper dbHelper;
    ImageView imganterior, imgproximo, imgGatoCachorro;
    int userId;
    Cursor c;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_banco_pets);

        txtnome = findViewById(R.id.txtnome);
        txtidade = findViewById(R.id.txtidade);
        txtraca = findViewById(R.id.txtraca);
        imganterior = findViewById(R.id.imganterior);
        imgproximo = findViewById(R.id.imgproximo);
        imgGatoCachorro = findViewById(R.id.imgGatoCachorro);
        btvacinas = findViewById(R.id.btvacinas);
        btEditPet = findViewById(R.id.btEditPet);
        btExcluirPet = findViewById(R.id.btExcluirPet);

        txtnome.setText("");
        txtidade.setText("");
        txtraca.setText("");

        userId = getIntent().getIntExtra("userId", -1);

        if (userId == -1) {
            MostraMensagemEncerrando("Erro: usuário não identificado.");
            return;
        }

        try {
            dbHelper = new DatabaseHelper(this);
            db = dbHelper.getWritableDatabase();

            c = buscarPetsDoUsuario();

            if (c.moveToFirst()) {
                exibirPetAtual();
            } else {
                MostraMensagemEncerrando("Nenhum pet encontrado para este usuário.");
            }

            imganterior.setOnClickListener(v -> {
                if (!c.isFirst()) {
                    c.moveToPrevious();
                    exibirPetAtual();
                }
            });

            imgproximo.setOnClickListener(v -> {
                if (!c.isLast()) {
                    c.moveToNext();
                    exibirPetAtual();
                }
            });

            btvacinas.setOnClickListener(view -> {
                if (c != null && !c.isClosed()) {
                    String especie = c.getString(c.getColumnIndex("especie"));
                    if (especie.equalsIgnoreCase("Cachorro")) {
                        startActivity(new Intent(this, Vacinas_Cachorro.class));
                    } else if (especie.equalsIgnoreCase("Gato")) {
                        startActivity(new Intent(this, Vacinas_Gato.class));
                    } else {
                        MostraMensagemEncerrando("Espécie do pet não reconhecida.");
                    }
                }
            });

            btExcluirPet.setOnClickListener(view -> {
                if (c != null && !c.isClosed()) {
                    String nome = c.getString(c.getColumnIndex("nome"));
                    int id = c.getInt(c.getColumnIndex("id"));

                    new AlertDialog.Builder(this)
                            .setTitle("Confirmar exclusão")
                            .setMessage("Tem certeza que deseja excluir o pet \"" + nome + "\"?")
                            .setPositiveButton("Sim", (dialog, which) -> {
                                int deletado = db.delete("pets", "id = ?", new String[]{String.valueOf(id)});
                                if (deletado > 0) {
                                    Toast.makeText(this, "Pet \"" + nome + "\" excluído com sucesso!", Toast.LENGTH_SHORT).show();
                                }
                                recarregarPets();
                            })
                            .setNegativeButton("Não", null)
                            .show();
                }
            });

            btEditPet.setOnClickListener(view -> {
                if (c != null && !c.isClosed()) {
                    int id = c.getInt(c.getColumnIndex("id"));
                    String nomeOriginal = c.getString(c.getColumnIndex("nome"));
                    String idadeOriginal = String.valueOf(c.getInt(c.getColumnIndex("idade")));
                    String racaOriginal = c.getString(c.getColumnIndex("raca"));

                    View layout = getLayoutInflater().inflate(R.layout.dialog_editar_pet, null);
                    EditText edtNome = layout.findViewById(R.id.edtNome);
                    EditText edtIdade = layout.findViewById(R.id.edtIdade);
                    EditText edtRaca = layout.findViewById(R.id.edtRaca);

                    edtNome.setText(nomeOriginal);
                    edtIdade.setText(idadeOriginal);
                    edtRaca.setText(racaOriginal);

                    new AlertDialog.Builder(this)
                            .setTitle("Editar Pet")
                            .setView(layout)
                            .setPositiveButton("Salvar", (dialog, which) -> {
                                String novoNome = edtNome.getText().toString().trim();
                                String novaIdade = edtIdade.getText().toString().trim();
                                String novaRaca = edtRaca.getText().toString().trim();

                                // Validação de campos vazios
                                if (novoNome.isEmpty() || novaIdade.isEmpty() || novaRaca.isEmpty()) {
                                    Toast.makeText(this, "Todos os campos devem ser preenchidos.", Toast.LENGTH_SHORT).show();
                                    return;
                                }

                                // Validação de comprimento
                                if (novoNome.length() > 30 || novaRaca.length() > 30) {
                                    Toast.makeText(this, "Nome e raça devem ter no máximo 30 caracteres.", Toast.LENGTH_SHORT).show();
                                    return;
                                }

                                // Validação se idade é número
                                int idadeConvertida;
                                try {
                                    idadeConvertida = Integer.parseInt(novaIdade);
                                    if (idadeConvertida < 0 || idadeConvertida > 50) {
                                        Toast.makeText(this, "Idade deve estar entre 0 e 50 anos.", Toast.LENGTH_SHORT).show();
                                        return;
                                    }
                                } catch (NumberFormatException e) {
                                    Toast.makeText(this, "Idade deve ser um número válido.", Toast.LENGTH_SHORT).show();
                                    return;
                                }

                                // Verifica alterações
                                StringBuilder alteracoes = new StringBuilder();
                                if (!novoNome.equals(nomeOriginal)) alteracoes.append("nome");
                                if (!novaIdade.equals(idadeOriginal)) {
                                    if (alteracoes.length() > 0) alteracoes.append(", ");
                                    alteracoes.append("idade");
                                }
                                if (!novaRaca.equals(racaOriginal)) {
                                    if (alteracoes.length() > 0) alteracoes.append(", ");
                                    alteracoes.append("raça");
                                }

                                if (alteracoes.length() == 0) {
                                    Toast.makeText(this, "Nenhuma alteração feita.", Toast.LENGTH_SHORT).show();
                                    return;
                                }

                                // Diálogo de confirmação
                                new AlertDialog.Builder(this)
                                        .setTitle("Confirmar alterações")
                                        .setMessage("Você tem certeza que deseja alterar " + alteracoes.toString() + "?")
                                        .setPositiveButton("Sim", (d, w) -> {
                                            ContentValues valores = new ContentValues();
                                            valores.put("nome", novoNome);
                                            valores.put("idade", idadeConvertida);
                                            valores.put("raca", novaRaca);

                                            int atualizados = db.update("pets", valores, "id = ?", new String[]{String.valueOf(id)});
                                            if (atualizados > 0) {
                                                Toast.makeText(this, "Alterações salvas com sucesso!", Toast.LENGTH_SHORT).show();
                                                recarregarPets();
                                            } else {
                                                Toast.makeText(this, "Erro ao atualizar pet.", Toast.LENGTH_SHORT).show();
                                            }
                                        })
                                        .setNegativeButton("Cancelar", null)
                                        .show();
                            })
                            .setNegativeButton("Cancelar", null)
                            .show();
                }
            });

        } catch (Exception e) {
            Log.e("BancoPets", "Erro ao carregar pets: " + e.toString());
            MostraMensagemEncerrando("Erro ao carregar pets: " + e.toString());
        }
    }

    private Cursor buscarPetsDoUsuario() {
        return db.query("pets", new String[]{
                        "id", "nome", "idade", "raca", "especie"
                }, "user_id = ?",
                new String[]{String.valueOf(userId)},
                null, null, null);
    }

    private void recarregarPets() {
        if (c != null && !c.isClosed()) c.close();
        c = buscarPetsDoUsuario();

        if (c.moveToFirst()) {
            exibirPetAtual();
        } else {
            Toast.makeText(this, "Todos os pets foram excluídos.", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void exibirPetAtual() {
        String nome = c.getString(c.getColumnIndex("nome"));
        int idade = c.getInt(c.getColumnIndex("idade"));
        String raca = c.getString(c.getColumnIndex("raca"));
        String especie = c.getString(c.getColumnIndex("especie"));

        txtnome.setText(nome);

        //Plural ou singular de "ano"
        String sufixoAno = idade <= 1 ? " ano" : " anos";
        txtidade.setText(idade + sufixoAno);

        txtraca.setText(raca);

        if (especie.equalsIgnoreCase("Cachorro")) {
            imgGatoCachorro.setImageResource(R.drawable.cachorro);
        } else if (especie.equalsIgnoreCase("Gato")) {
            imgGatoCachorro.setImageResource(R.drawable.gato);
        }
    }

    public void MostraMensagemEncerrando(String str) {
        AlertDialog.Builder dialogo = new AlertDialog.Builder(Banco_Pets_activity.this);
        dialogo.setTitle("Aviso");
        dialogo.setMessage(str);
        dialogo.setCancelable(false);
        dialogo.setNeutralButton("Ok", (dialog, which) -> {
            dialog.dismiss();
            finish();
        });
        dialogo.show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (c != null && !c.isClosed()) c.close();
        if (db != null && db.isOpen()) db.close();
    }
}
