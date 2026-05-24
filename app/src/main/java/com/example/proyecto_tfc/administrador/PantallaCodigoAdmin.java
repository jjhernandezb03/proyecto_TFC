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




        // Referencias a la vista
        botonVerificar = findViewById(R.id.botonVerificar);
        editCodigo = findViewById(R.id.editCodigo);

        botonVerificar.setOnClickListener(v -> {
            String codigoIntroducido = "";
            if (editCodigo.getText() != null) {
                codigoIntroducido = editCodigo.getText().toString().trim();
            }

            if (codigoIntroducido.isEmpty()) {
                Toast.makeText(this, "Introduce el código de acceso", Toast.LENGTH_SHORT).show();
                return;
            }

            if (codigoIntroducido.equals(CODIGO_ADMIN)) {
                Toast.makeText(this, "Código correcto", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(PantallaCodigoAdmin.this, InicioSesionAdministrador.class);
                startActivity(intent);
                // Opcional: cerrar esta pantalla para que no vuelva atrás
                // finish();
            } else {
                Toast.makeText(this, "Código incorrecto", Toast.LENGTH_SHORT).show();
            }
        });






    }
}