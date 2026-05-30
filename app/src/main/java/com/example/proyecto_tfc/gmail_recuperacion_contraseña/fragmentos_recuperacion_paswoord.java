package com.example.proyecto_tfc.gmail_recuperacion_contraseña;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.proyecto_tfc.Fragmento_InicioSesion;
import com.example.proyecto_tfc.MainActivity_IncioRegistro;
import com.example.proyecto_tfc.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;

/**
 * fragmentos_recuperacion_paswoord.java
 *
 * Fragment encargado de gestionar la recuperación de contraseña del usuario
 * mediante el envío de un correo electrónico a través de Firebase Authentication.
 *
 * Este fragment permite:
 * - Introducir y validar el correo electrónico del usuario.
 * - Verificar que el formato del correo sea válido.
 * - Enviar un correo de recuperación de contraseña utilizando FirebaseAuth.
 * - Mostrar mensajes de confirmación o error mediante Toast.
 * - Navegar de vuelta al fragmento de inicio de sesión tras el envío.
 *
 * La validación del correo se realiza antes de realizar la petición a Firebase
 * para evitar llamadas innecesarias al servicio.
 */

public class fragmentos_recuperacion_paswoord extends Fragment {

    private FirebaseAuth auth;
    private TextInputLayout layoutCorreoRecuperacion;
    private TextInputEditText editCorreoRecuperacion;
    private Button btnEnviarCorreo;
    private ImageButton botonVolver;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_fragmentos_recuperacion_paswoord, container, false);

        auth = FirebaseAuth.getInstance();

        layoutCorreoRecuperacion = v.findViewById(R.id.layoutCorreoRecuperacion);
        editCorreoRecuperacion = v.findViewById(R.id.editCorreoRecuperacion);
        btnEnviarCorreo = v.findViewById(R.id.btnEnviarCorreo);
        botonVolver = v.findViewById(R.id.btnVolver);

        btnEnviarCorreo.setOnClickListener(view -> {
            String correo = editCorreoRecuperacion.getText().toString().trim();

            // Limpia errores anteriores antes de volver a validar
            layoutCorreoRecuperacion.setError(null);

            // Validaciones del correo igual que en el fragmento de registro
            boolean validacion = true;

            if (TextUtils.isEmpty(correo)) {
                layoutCorreoRecuperacion.setError("El correo es obligatorio");
                validacion = false;
            } else if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                layoutCorreoRecuperacion.setError("Correo electrónico inválido");
                validacion = false;
            }

            if (validacion) {
                // Firebase envía el correo de recuperación automáticamente
                auth.sendPasswordResetEmail(correo)
                        .addOnSuccessListener(unused -> {
                            Toast.makeText(getActivity(),
                                    "Correo enviado, revisa tu gmail",
                                    Toast.LENGTH_LONG).show();
                            // Vuelve al login después de enviar el correo
                            ((MainActivity_IncioRegistro) getActivity()).loadFragment(new Fragmento_InicioSesion());
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(getActivity(),
                                    "Error: " + e.getMessage(),
                                    Toast.LENGTH_LONG).show();
                        });
            }
        });

        // Este boton vuelve a la pantalla de inicio de sesion
        botonVolver.setOnClickListener(view -> {
            getParentFragmentManager().popBackStack();
        });

        return v;
    }
}