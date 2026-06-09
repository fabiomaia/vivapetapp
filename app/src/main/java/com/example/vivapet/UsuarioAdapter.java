package com.example.vivapet;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class UsuarioAdapter extends RecyclerView.Adapter<UsuarioAdapter.UsuarioViewHolder> {

    private List<Usuario> listaUsuarios;

    public UsuarioAdapter(List<Usuario> listaUsuarios) {
        this.listaUsuarios = listaUsuarios;
    }

    @NonNull
    @Override
    public UsuarioViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_usuario, parent, false);
        return new UsuarioViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UsuarioViewHolder holder, int position) {
        Usuario usuario = listaUsuarios.get(position);

        holder.txtNome.setText(usuario.getNome());
        holder.txtLogin.setText("Login: " + usuario.getEmail());
        holder.txtSenha.setText("Senha: " + usuario.getSenha());

        if (usuario.isPossuiPets()) {
            holder.txtPossuiPets.setText("Possui Pets: Sim");
            holder.txtPossuiPets.setTextColor(holder.itemView.getContext().getResources().getColor(android.R.color.holo_green_dark));
            holder.btEditarPets.setVisibility(View.VISIBLE);
        } else {
            holder.txtPossuiPets.setText("Possui Pets: Não");
            holder.txtPossuiPets.setTextColor(holder.itemView.getContext().getResources().getColor(android.R.color.holo_red_dark));
            holder.btEditarPets.setVisibility(View.GONE);
        }

        // Ação do botão Editar Usuário
        holder.btEditarUsuario.setOnClickListener(v -> {
            abrirPopupEdicao(v.getContext(), usuario, position);
        });

        // Ação do botão Editar Pets
        holder.btEditarPets.setOnClickListener(v -> {
            abrirPopupEdicaoPet(v.getContext(), usuario);
        });
    }

    @Override
    public int getItemCount() {
        return listaUsuarios.size();
    }

    // Método que constrói e gerencia o Popup de Edição do Usuário
    private void abrirPopupEdicao(Context context, Usuario usuario, int position) {
        Dialog dialog = new Dialog(context);
        dialog.setContentView(R.layout.dialog_editar_usuario_admin);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        EditText edtNome = dialog.findViewById(R.id.edtDialogNome);
        EditText edtEmail = dialog.findViewById(R.id.edtDialogEmail);
        EditText edtSenha = dialog.findViewById(R.id.edtDialogSenha);
        Button btConfirmar = dialog.findViewById(R.id.btDialogConfirmar);
        Button btExcluir = dialog.findViewById(R.id.btDialogExcluir);
        Button btVoltar = dialog.findViewById(R.id.btDialogVoltar);

        edtNome.setText(usuario.getNome());
        edtEmail.setText(usuario.getEmail());
        edtSenha.setText(usuario.getSenha());

        DatabaseHelper dbHelper = new DatabaseHelper(context);

        btVoltar.setOnClickListener(v -> dialog.dismiss());

        btConfirmar.setOnClickListener(v -> {
            String novoNome = edtNome.getText().toString().trim();
            String novoEmail = edtEmail.getText().toString().trim();
            String novaSenha = edtSenha.getText().toString().trim();

            if (novoNome.isEmpty() || novoEmail.isEmpty() || novaSenha.isEmpty()) {
                Toast.makeText(context, "Preencha todos os campos!", Toast.LENGTH_SHORT).show();
                return;
            }

            StringBuilder resumoAlteracoes = new StringBuilder();
            boolean houveAlteracao = false;

            if (!novoNome.equals(usuario.getNome())) {
                resumoAlteracoes.append("• Nome: \"").append(usuario.getNome()).append("\" ➔ \"").append(novoNome).append("\"\n");
                houveAlteracao = true;
            }
            if (!novoEmail.equals(usuario.getEmail())) {
                resumoAlteracoes.append("• E-mail: \"").append(usuario.getEmail()).append("\" ➔ \"").append(novoEmail).append("\"\n");
                houveAlteracao = true;
            }
            if (!novaSenha.equals(usuario.getSenha())) {
                resumoAlteracoes.append("• Senha: \"").append(usuario.getSenha()).append("\" ➔ \"").append(novaSenha).append("\"\n");
                houveAlteracao = true;
            }

            if (!houveAlteracao) {
                Toast.makeText(context, "Nenhuma alteração foi feita.", Toast.LENGTH_SHORT).show();
                return;
            }

            new AlertDialog.Builder(context)
                    .setTitle("Confirmar Modificações")
                    .setMessage("Foram detectadas as seguintes alterações:\n\n" + resumoAlteracoes.toString() + "\nDeseja aplicar a alteração desses dados?")
                    .setPositiveButton("Sim", (dialogInterface, i) -> {
                        try {
                            SQLiteDatabase db = dbHelper.getWritableDatabase();
                            db.execSQL("UPDATE usuarios SET nome = ?, email = ?, senha = ? WHERE id = ?",
                                    new Object[]{novoNome, novoEmail, novaSenha, usuario.getId()});
                            db.close();

                            usuario.setNome(novoNome);
                            usuario.setEmail(novoEmail);
                            usuario.setSenha(novaSenha);
                            notifyItemChanged(position);

                            Toast.makeText(context, "Dados atualizados com sucesso!", Toast.LENGTH_SHORT).show();
                            dialog.dismiss();

                        } catch (Exception e) {
                            Toast.makeText(context, "Erro ao atualizar: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    })
                    .setNegativeButton("Não", null)
                    .show();
        });

        btExcluir.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("AVISO CRÍTICO")
                    .setMessage("TEM CERTEZA QUE DESEJA EXCLUIR?\nTODOS OS PETS CADASTRADOS NESSE USUÁRIO TAMBÉM SERÃO EXCLUÍDOS. ESSA AÇÃO SERÁ PERMANENTE.")
                    .setPositiveButton("Sim", (dialogInterface, i) -> {
                        try {
                            SQLiteDatabase db = dbHelper.getWritableDatabase();
                            db.execSQL("DELETE FROM pets WHERE user_id = ?", new Object[]{usuario.getId()});
                            db.execSQL("DELETE FROM usuarios WHERE id = ?", new Object[]{usuario.getId()});
                            db.close();

                            listaUsuarios.remove(position);
                            notifyItemRemoved(position);
                            notifyItemRangeChanged(position, listaUsuarios.size());

                            Toast.makeText(context, "Usuário e pets excluídos permanentemente.", Toast.LENGTH_LONG).show();
                            dialog.dismiss();

                        } catch (Exception e) {
                            Toast.makeText(context, "Erro ao excluir: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    })
                    .setNegativeButton("Não", null)
                    .show();
        });

        dialog.show();
    }

    // Fluxo que gerencia a seleção de múltiplos ou edição direta de pet
    private void abrirPopupEdicaoPet(Context context, Usuario usuario) {
        DatabaseHelper dbHelper = new DatabaseHelper(context);
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        List<Integer> idsPets = new ArrayList<>();
        List<String> nomesPets = new ArrayList<>();

        Cursor cursor = db.rawQuery("SELECT id, nome FROM pets WHERE user_id = ?",
                new String[]{String.valueOf(usuario.getId())});

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    idsPets.add(cursor.getInt(0));
                    nomesPets.add(cursor.getString(1));
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        db.close();

        if (idsPets.isEmpty()) {
            Toast.makeText(context, "Este usuário não possui pets cadastrados.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (idsPets.size() == 1) {
            abrirFormularioEdicaoPetFinal(context, idsPets.get(0));
        } else {
            Dialog dialogSelecao = new Dialog(context);
            dialogSelecao.setContentView(R.layout.dialog_selecionar_pet);
            dialogSelecao.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

            Spinner spListaPets = dialogSelecao.findViewById(R.id.spListaPets);
            Button btConfirmar = dialogSelecao.findViewById(R.id.btConfirmarSelecao);
            Button btCancelar = dialogSelecao.findViewById(R.id.btCancelarSelecao);

            android.widget.ArrayAdapter<String> spinnerAdapter = new android.widget.ArrayAdapter<>(
                    context, android.R.layout.simple_spinner_item, nomesPets);
            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spListaPets.setAdapter(spinnerAdapter);

            btCancelar.setOnClickListener(v -> dialogSelecao.dismiss());

            btConfirmar.setOnClickListener(v -> {
                int posicaoSelecionada = spListaPets.getSelectedItemPosition();
                int petIdEscolhido = idsPets.get(posicaoSelecionada);

                dialogSelecao.dismiss();
                abrirFormularioEdicaoPetFinal(context, petIdEscolhido);
            });

            dialogSelecao.show();
        }
    }

    // Pop-up Final com o formulário do pet escolhido e ações mapeadas
    private void abrirFormularioEdicaoPetFinal(Context context, int petId) {
        Dialog dialog = new Dialog(context);
        dialog.setContentView(R.layout.dialog_editar_pet_admin);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        EditText edtNome = dialog.findViewById(R.id.edtPetNome);
        EditText edtIdade = dialog.findViewById(R.id.edtPetIdade);
        EditText edtRaca = dialog.findViewById(R.id.edtPetRaca);
        RadioGroup rgEspecie = dialog.findViewById(R.id.rgPetEspecie);
        RadioButton rbCachorro = dialog.findViewById(R.id.rbCachorro);
        RadioButton rbGato = dialog.findViewById(R.id.rbGato);

        Button btConfirmar = dialog.findViewById(R.id.btPetConfirmar);
        Button btExcluir = dialog.findViewById(R.id.btPetExcluir);
        Button btVoltar = dialog.findViewById(R.id.btPetVoltar);

        DatabaseHelper dbHelper = new DatabaseHelper(context);
        SQLiteDatabase dbRead = dbHelper.getReadableDatabase();

        final String[] petNomeOriginal = {""};
        final int[] petIdadeOriginal = {0};
        final String[] petRacaOriginal = {""};
        final String[] petEspecieOriginal = {""};

        Cursor cursor = dbRead.rawQuery("SELECT nome, idade, raca, especie FROM pets WHERE id = ?",
                new String[]{String.valueOf(petId)});

        if (cursor != null && cursor.moveToFirst()) {
            petNomeOriginal[0] = cursor.getString(0);
            petIdadeOriginal[0] = cursor.getInt(1);
            petRacaOriginal[0] = cursor.getString(2);
            petEspecieOriginal[0] = cursor.getString(3);

            edtNome.setText(petNomeOriginal[0]);
            edtIdade.setText(String.valueOf(petIdadeOriginal[0]));
            edtRaca.setText(petRacaOriginal[0]);

            if (petEspecieOriginal[0].equalsIgnoreCase("Cachorro")) {
                rbCachorro.setChecked(true);
            } else if (petEspecieOriginal[0].equalsIgnoreCase("Gato")) {
                rbGato.setChecked(true);
            }
            cursor.close();
        }
        dbRead.close();

        btVoltar.setOnClickListener(v -> dialog.dismiss());

        // Botão Confirmar Alterações do Pet
        btConfirmar.setOnClickListener(v -> {
            String novoNome = edtNome.getText().toString().trim();
            String idadeStr = edtIdade.getText().toString().trim();
            String novaRaca = edtRaca.getText().toString().trim();

            if (novoNome.isEmpty() || idadeStr.isEmpty() || novaRaca.isEmpty() || rgEspecie.getCheckedRadioButtonId() == -1) {
                Toast.makeText(context, "Preencha todos os campos!", Toast.LENGTH_SHORT).show();
                return;
            }

            int novaIdade = Integer.parseInt(idadeStr);
            String novaEspecie = rbCachorro.isChecked() ? "Cachorro" : "Gato";

            StringBuilder resumoAlteracoes = new StringBuilder();
            boolean houveAlteracao = false;

            if (!novoNome.equals(petNomeOriginal[0])) { resumoAlteracoes.append("• Nome: \"").append(petNomeOriginal[0]).append("\" ➔ \"").append(novoNome).append("\"\n"); houveAlteracao = true; }
            if (novaIdade != petIdadeOriginal[0]) { resumoAlteracoes.append("• Idade: \"").append(petIdadeOriginal[0]).append(" anos\" ➔ \"").append(novaIdade).append(" anos\"\n"); houveAlteracao = true; }
            if (!novaRaca.equals(petRacaOriginal[0])) { resumoAlteracoes.append("• Raça: \"").append(petRacaOriginal[0]).append("\" ➔ \"").append(novaRaca).append("\"\n"); houveAlteracao = true; }
            if (!novaEspecie.equals(petEspecieOriginal[0])) { resumoAlteracoes.append("• Espécie: \"").append(petEspecieOriginal[0]).append("\" ➔ \"").append(novaEspecie).append("\"\n"); houveAlteracao = true; }

            if (!houveAlteracao) {
                Toast.makeText(context, "Nenhuma alteração foi feita no pet.", Toast.LENGTH_SHORT).show();
                return;
            }

            new AlertDialog.Builder(context)
                    .setTitle("Confirmar Modificações")
                    .setMessage("Foram detectadas as seguintes alterações:\n\n" + resumoAlteracoes.toString() + "\nDeseja aplicar a alteração?")
                    .setPositiveButton("Sim", (d, i) -> {
                        try {
                            SQLiteDatabase dbWrite = dbHelper.getWritableDatabase();
                            dbWrite.execSQL("UPDATE pets SET nome = ?, idade = ?, raca = ?, especie = ? WHERE id = ?",
                                    new Object[]{novoNome, novaIdade, novaRaca, novaEspecie, petId});
                            dbWrite.close();
                            Toast.makeText(context, "Pet atualizado com sucesso!", Toast.LENGTH_SHORT).show();
                            dialog.dismiss();
                        } catch (Exception e) {
                            Toast.makeText(context, "Erro ao atualizar pet: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    })
                    .setNegativeButton("Não", null)
                    .show();
        });

        // Botão Excluir Pet (Aviso Crítico)
        btExcluir.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("AVISO CRÍTICO")
                    .setMessage("TEM CERTEZA QUE DESEJA EXCLUIR?\nESTE PET SERÁ APAGADO DEFINITIVAMENTE. ESSA AÇÃO SERÁ PERMANENTE.")
                    .setPositiveButton("Sim", (d, i) -> {
                        try {
                            SQLiteDatabase dbWrite = dbHelper.getWritableDatabase();
                            dbWrite.execSQL("DELETE FROM pets WHERE id = ?", new Object[]{petId});
                            dbWrite.close();
                            Toast.makeText(context, "Pet excluído permanentemente.", Toast.LENGTH_LONG).show();
                            dialog.dismiss();
                        } catch (Exception e) {
                            Toast.makeText(context, "Erro ao excluir pet: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    })
                    .setNegativeButton("Não", null)
                    .show();
        });

        dialog.show();
    }

    public static class UsuarioViewHolder extends RecyclerView.ViewHolder {
        TextView txtNome, txtLogin, txtSenha, txtPossuiPets;
        Button btEditarPets, btEditarUsuario;

        public UsuarioViewHolder(@NonNull View itemView) {
            super(itemView);
            txtNome = itemView.findViewById(R.id.itemTxtNome);
            txtLogin = itemView.findViewById(R.id.itemTxtLogin);
            txtSenha = itemView.findViewById(R.id.itemTxtSenha);
            txtPossuiPets = itemView.findViewById(R.id.itemTxtPossuiPets);
            btEditarPets = itemView.findViewById(R.id.btEditarPets);
            btEditarUsuario = itemView.findViewById(R.id.btEditarUsuario);
        }
    }
}