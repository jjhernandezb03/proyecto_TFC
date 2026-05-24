package com.example.proyecto_tfc;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.proyecto_tfc.administrador.PantallaCodigoAdmin;

public class EleccionAcceso extends AppCompatActivity {

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_eleccion_acceso);

        findViewById(R.id.boton_cliente).setOnClickListener((v) -> {

            Intent intent = new Intent(EleccionAcceso.this, MainActivity_IncioRegistro.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.boton_administrador).setOnClickListener((v) -> {

            Intent intent = new Intent(EleccionAcceso.this, PantallaCodigoAdmin.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }
}