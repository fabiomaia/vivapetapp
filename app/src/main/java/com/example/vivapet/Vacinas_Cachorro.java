package com.example.vivapet;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

public class Vacinas_Cachorro extends AppCompatActivity {


    private Button btMapa;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacinas_cachorro);

        btMapa = findViewById(R.id.btMapa);

        btMapa.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Criamos a Intent apontando da tela atual (origem) para a TelaMapaVet (destino)
                Intent irParaMapa = new Intent(Vacinas_Cachorro.this, TelaMapaVet.class);

                // Iniciamos a Activity usando a variável correta que acabamos de criar
                startActivity(irParaMapa);
            }
        });
    }
}