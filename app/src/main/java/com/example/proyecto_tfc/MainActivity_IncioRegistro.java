package com.example.proyecto_tfc;


import android.annotation.SuppressLint;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

public class MainActivity_IncioRegistro extends AppCompatActivity {

    /**
     * Método onCreate que inicializa la actividad y configura los listeners para los botones
     * de login y registro, cargando sus respectivos fragmentos.
     *
     * @param savedInstanceState Estado guardado de la instancia.
     */

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Cargar el fragmento de inicio de sesión por defecto al hacer clic en el botón
        findViewById(R.id.b_inicioSesion).setOnClickListener((v) -> {
            loadFragment(new Fragmento_InicioSesion());
        });

        // Cargar el fragmento de registro al hacer clic en el botón
        findViewById(R.id.b_registrarse).setOnClickListener((v) -> {
            loadFragment(new Fragmento_Registro());
        });

    }

    /**
     * Función para cargar un fragmento en el contenedor principal de la actividad.
     *
     * @param fragment Fragmento que se desea mostrar.
     */
    public void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.main, fragment)
                .addToBackStack(null)
                .commit();
    }
}
