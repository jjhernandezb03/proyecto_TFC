package com.example.proyecto_tfc.administrador;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.proyecto_tfc.EleccionAcceso;
import  com.example.proyecto_tfc.administrador.InicioSesionAdministrador;
import com.example.proyecto_tfc.PantallaPrincipal;
import com.example.proyecto_tfc.R;
import com.google.android.material.textfield.TextInputEditText;

import org.checkerframework.common.subtyping.qual.Bottom;

public class PantallaCodigoAdmin extends AppCompatActivity {

    private Button botonVerificar;
    private TextInputEditText editCodigo;
    private ImageButton botonVolver;
    // Código secreto de administrador
    private static final String CODIGO_ADMIN = "15090222Jj.";


    /**
     * PantallaCodigoAdmin.java
     *
     * Activity encargada de verificar el código de acceso de administrador
     * antes de permitir el acceso al inicio de sesión del panel administrativo.
     *
     * Esta pantalla actúa como una capa de seguridad adicional, solicitando
     * un código secreto previamente definido para poder acceder al login de administrador.
     *
     * Funcionalidades principales:
     * - Verificar el código introducido por el usuario.
     * - Permitir acceso al inicio de sesión del administrador si el código es correcto.
     * - Bloquear el acceso si el código es incorrecto.
     * - Permitir volver a la pantalla de selección de acceso.
     *
     * El código se valida de forma local antes de continuar con el flujo de navegación.
     *
     * @author Jose Joaquín
     * @version 1.0
     */

    @SuppressLint("MissingInflatedId")

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pantalla_codigo_admin);

        botonVolver = findViewById(R.id.botonVolver);
        botonVolver.setOnClickListener(v -> {
            //Con esta linea vuelvo a la pantalla anterior
            Intent intent = new Intent(PantallaCodigoAdmin.this , EleccionAcceso.class);
            startActivity(intent);
            finish();
        });




        botonVerificar = findViewById(R.id.botonVerificar);
        editCodigo = findViewById(R.id.editCodigo);

        botonVerificar.setOnClickListener(v -> {

            // Obtiene el código introducido por el usuario
            String codigoIntroducido = "";
            if (editCodigo.getText() != null) {
                codigoIntroducido = editCodigo.getText().toString().trim();
            }

            if (codigoIntroducido.isEmpty()) {
                Toast.makeText(this, "Introduce el código de acceso", Toast.LENGTH_SHORT).show();
                return;
            }

            // Verifica si el código coincide con el código de administrador
            if (codigoIntroducido.equals(CODIGO_ADMIN)) {
                Toast.makeText(this, "Código correcto", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(PantallaCodigoAdmin.this, InicioSesionAdministrador.class);
                startActivity(intent);

            } else {
                Toast.makeText(this, "Código incorrecto", Toast.LENGTH_SHORT).show();
            }
        });






    }
}