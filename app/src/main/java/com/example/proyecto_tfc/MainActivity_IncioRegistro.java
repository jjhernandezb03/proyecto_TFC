package com.example.proyecto_tfc;


import android.annotation.SuppressLint;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;


/**
 * MainActivity_IncioRegistro.java
 *
 * Activity principal encargada de gestionar el acceso al sistema de inicio de sesión
 * y registro de usuarios mediante la carga de fragmentos.
 *
 * Esta clase permite:
 * - Mostrar el fragmento de inicio de sesión.
 * - Mostrar el fragmento de registro de usuario.
 * - Gestionar la navegación entre fragmentos dentro de la misma actividad.
 *
 * Funciona como contenedor principal del flujo de autenticación, permitiendo
 * alternar entre login y registro sin cambiar de Activity.
 */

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
