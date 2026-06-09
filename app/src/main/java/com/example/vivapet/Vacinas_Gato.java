package com.example.vivapet;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

public class Vacinas_Gato extends AppCompatActivity {

    Button btMapa1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacinas_gato);

        btMapa1 = findViewById(R.id.btMapa1);

        btMapa1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Criamos a Intent apontando da tela atual (origem) para a TelaMapaVet (destino)
                Intent irParaMapa = new Intent(Vacinas_Gato.this, TelaMapaVet.class);
                // Iniciamos a Activity usando a variável correta que acabamos de criar
                startActivity(irParaMapa);
            }
        });
    }
}