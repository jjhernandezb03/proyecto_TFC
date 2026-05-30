package com.example.proyecto_tfc.administrador;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.proyecto_tfc.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;

/**
 * InicioSesionAdministrador.java
 *
 * Activity encargada de gestionar el inicio de sesión de los usuarios administradores
 * de la aplicación mediante Firebase Authentication.
 *
 * Esta clase permite:
 * - Introducir y validar el correo electrónico del administrador - usuario unico.
 * - Validar la contraseña antes de realizar la autenticación.
 * - Iniciar sesión utilizando Firebase Authentication.
 * - Redirigir a la pantalla principal del panel de administración en caso de éxito.
 * - Mostrar mensajes de error o confirmación mediante Toast.
 *
 *
 */

public class InicioSesionAdministrador extends AppCompatActivity {

    private FirebaseAuth auth;
    private TextInputLayout layoutUsuarioAdmin, layoutPasswordAdmin;
    private TextInputEditText editUsuario, editPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inicio_sesion_administrador);

        auth = FirebaseAuth.getInstance();

        layoutUsuarioAdmin = findViewById(R.id.layoutUsuarioAdmin);
        layoutPasswordAdmin = findViewById(R.id.layoutPasswordAdmin);
        editUsuario = findViewById(R.id.editUsuarioAdmin);
        editPassword = findViewById(R.id.editPasswordAdmin);

        Button btnIniciar = findViewById(R.id.btnIniciarSesionAdmin);
        btnIniciar.setOnClickListener(v -> {
            String correo = editUsuario.getText().toString().trim();
            String password = editPassword.getText().toString().trim();

            // Limpia errores anteriores
            layoutUsuarioAdmin.setError(null);
            layoutPasswordAdmin.setError(null);
             // Validaciones campos de incicio sesion - Correo y contraseña - (usario ya guardado en Firebase)
            boolean validacion = true;

            if (TextUtils.isEmpty(correo)) {
                layoutUsuarioAdmin.setError("El correo es obligatorio");
                validacion = false;
            } else if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                layoutUsuarioAdmin.setError("Correo electrónico inválido");
                validacion = false;
            }
            if (TextUtils.isEmpty(password)) {
                layoutPasswordAdmin.setError("La contraseña es obligatoria");
                validacion = false;
            } else if (password.length() < 6) {
                layoutPasswordAdmin.setError("Debe tener al menos 6 caracteres");
                validacion = false;
            }

            if (validacion) {
                // Inicia sesión con Firebase Authentication  - (Usuario ya creado)
                auth.signInWithEmailAndPassword(correo, password)
                        .addOnSuccessListener(authResult -> {
                            Toast.makeText(this, "Bienvenido Administrador", Toast.LENGTH_SHORT).show();
                            //TODO : Se pone el fondo de pantalla al incia sesiion admin
                            Intent intent = new Intent(InicioSesionAdministrador.this, PantallaAdministrador.class);
                            // Esto limpia  el historial de pantallas anteriores
                           // intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            // Mensaje de error en español
                            Toast.makeText(this, "Correo o contraseña incorrectos", Toast.LENGTH_LONG).show();
                        });
            }
        });
    }
}