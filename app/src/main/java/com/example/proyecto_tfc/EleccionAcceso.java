package com.example.proyecto_tfc;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.proyecto_tfc.administrador.PantallaCodigoAdmin;

/**
 * EleccionAcceso.java
 *
 * Activity inicial que permite al usuario seleccionar el tipo de acceso
 * a la aplicación: cliente o administrador.
 *
 * Dependiendo de la opción seleccionada, el usuario es redirigido a:
 * - Flujo de inicio de sesión/registro para clientes.
 * - Pantalla de verificación de código para administradores.
 *
 * Esta pantalla actúa como punto de entrada principal de la aplicación,
 * separando los flujos de usuario y administrador para mantener la seguridad
 * y la organización del sistema.
  **/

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