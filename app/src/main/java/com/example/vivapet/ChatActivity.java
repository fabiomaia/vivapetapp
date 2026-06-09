package com.example.vivapet;

import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import java.text.Normalizer;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class ChatActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ChatAdapter adapter;
    private List<Mensagem> mensagens;
    private EditText editMensagem;
    private Button btnEnviar;
    private String nomePetShop;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        // Esconde a ActionBar nativa (aquela roxa padrão do Android)
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        if (getIntent() != null && getIntent().hasExtra("NOME_PETSHOP")) {
            nomePetShop = getIntent().getStringExtra("NOME_PETSHOP");
        } else {
            nomePetShop = "Pet Shop";
        }

        // Mapeia o título do nosso novo banner e define o nome da clínica
        TextView tvTituloBanner = findViewById(R.id.tvTituloBanner);
        tvTituloBanner.setText("Chat com " + nomePetShop);

        recyclerView = findViewById(R.id.recyclerViewChat);
        editMensagem = findViewById(R.id.editMensagem);
        btnEnviar = findViewById(R.id.btnEnviar);

        mensagens = new ArrayList<>();
        adapter = new ChatAdapter(mensagens);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        simularRespostaAtendente("Olá! Seja bem-vindo(a) ao canal de atendimento da " + nomePetShop + ". Eu sou a Vivi, sua atendente virtual. Como posso ajudar hoje?");

        btnEnviar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String texto = editMensagem.getText().toString().trim();
                if (!texto.isEmpty()) {
                    mensagens.add(new Mensagem(texto, true));
                    adapter.notifyItemInserted(mensagens.size() - 1);
                    recyclerView.scrollToPosition(mensagens.size() - 1);
                    editMensagem.setText("");

                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            processarRespostaAutomatica(texto);
                        }
                    }, 1500);
                }
            }
        });
    }

    private void simularRespostaAtendente(String texto) {
        mensagens.add(new Mensagem(texto, false));
        adapter.notifyItemInserted(mensagens.size() - 1);
        recyclerView.scrollToPosition(mensagens.size() - 1);
    }

    private void processarRespostaAutomatica(String mensagemUsuario) {
        String resposta;

        // Converte para minúscula e remove os acentos (ex: "vacinação" vira "vacinacao")
        String msgLimpa = removerAcentos(mensagemUsuario.toLowerCase());

        if (msgLimpa.contains("banho") || msgLimpa.contains("tosa")) {
            resposta = "Com certeza! Os nossos horários de banho e tosa estão disponíveis de segunda a sábado. Gostaria de agendar um horário para o seu pet?";

        } else if (msgLimpa.contains("consulta") || msgLimpa.contains("veterinario")) {
            resposta = "Temos médicos veterinários plantonistas e especialistas. Qual seria a principal necessidade do seu companheiro hoje?";

        } else if (msgLimpa.contains("vacina")) {
            // Nova regra: Vacinas
            resposta = "Trabalhamos com as principais vacinas do mercado para proteger seu pet! Temos a V10 (múltipla canina), Antirrábica, Gripe, Giárdia e a V4/V5 para felinos. Gostaria de verificar valores ou agendar uma aplicação?";

        } else if (msgLimpa.contains("castra")) {
            // Nova regra: Castração (busca por castração, castrar, etc)
            resposta = "Nossas cirurgias de castração são realizadas no período da manhã. Os valores variam de acordo com a espécie, peso e sexo do animal. Para sua segurança, é necessário passar por uma avaliação e exames pré-cirúrgicos. Deseja agendar a avaliação?";

        } else if (msgLimpa.contains("endereco") || msgLimpa.contains("local")) {
            // Nova regra: Endereço
            resposta = "Nossa clínica fica bem localizada e com fácil acesso! Como o aplicativo VivaPet exibe várias de nossas unidades no mapa, você pode conferir nossa localização exata fechando este chat e clicando no ícone do mapa. Posso te ajudar com mais alguma informação?";

        } else if (msgLimpa.contains("horario") || msgLimpa.contains("funcionamento") || msgLimpa.contains("aberto")) {
            // Nova regra: Horários
            resposta = "Nosso horário de funcionamento padrão é de segunda a sexta, das 08h às 19h, e aos sábados das 08h às 14h. Temos plantão veterinário para emergências. Como posso te auxiliar neste momento?";

        } else {
            // Resposta padrão caso o robô não entenda
            resposta = "Entendi perfeitamente. Um dos nossos atendentes humanos logo dará continuidade ao seu chamado para te ajudar com isso. Aguarde só um momento, por favor!";
        }

        simularRespostaAtendente(resposta);
    }

    // Função auxiliar que remove acentos de qualquer palavra digitada
    private String removerAcentos(String texto) {
        if (texto == null) {
            return "";
        }
        String normalizado = Normalizer.normalize(texto, Normalizer.Form.NFD);
        // Substitui tudo que for marcação de acento por nada
        return normalizado.replaceAll("[\\p{InCombiningDiacriticalMarks}]", "");
    }
}