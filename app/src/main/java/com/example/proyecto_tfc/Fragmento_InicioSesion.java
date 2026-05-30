/**
 * Fragmento_InicioSesion.java
 *
 * Fragmento encargado de manejar el inicio de sesión de usuarios mediante Firebase Authentication.
 * También permite recordar el correo y contraseña del usuario mediante SharedPreferences si se marca el CheckBox.
 *
 * Utiliza Firebase para autenticar usuarios registrados y SharedPreferences para la funcionalidad de "recordarme".
 *
 * @author Jose Joaquín
 * @version 1.0
 * @since 2025-05-25
 */

package com.example.proyecto_tfc;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.proyecto_tfc.gmail_recuperacion_contraseña.fragmentos_recuperacion_paswoord;
import com.example.proyecto_tfc.terminos.Fragmentos_Terminos;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class Fragmento_InicioSesion extends Fragment {

    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private EditText gmail, contrasenia;
    private TextInputLayout layoutCorreoInicio, layoutContraseniaInicio;
    private CheckBox checkboxInicio;
    private Button boton_olvidasteContraseña;

    /**
     * Crea la vista del fragmento e inicializa los campos, Firebase y SharedPreferences.
     * Configura el comportamiento del inicio de sesión y del checkbox "recordar sesión".
     *
     * @param inflater Objeto usado para inflar la vista del fragmento.
     * @param container Contenedor padre de la vista, si aplica.
     * @param savedInstanceState Datos persistentes si el fragmento se está recreando.
     * @return La vista raíz inflada del fragmento.
     */
    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_fragmento__inicio_sesion, container, false);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        gmail = view.findViewById(R.id.correoInicioSesion);
        contrasenia = view.findViewById(R.id.contraseniaInicioSesion);
        checkboxInicio = view.findViewById(R.id.checkboxInicioSesion);
        layoutCorreoInicio = view.findViewById(R.id.layoutCorreoInicio);
        layoutContraseniaInicio = view.findViewById(R.id.layoutContraseniaInicio);

        // La linea sirve para llamar al SharedPreferences llamado configuraciones
        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("configuraciones", Context.MODE_PRIVATE);
        // Esta crea un editor del Shareprefrences
        SharedPreferences.Editor editor = sharedPreferences.edit();

        // Este if sirve para que si el valor guardado con la clave recordar es verdadero
        // se carga automáticamente el correo y la contraseña guardados
        if (sharedPreferences.getBoolean("recordar", false)) {
            gmail.setText(sharedPreferences.getString("correo", ""));
            contrasenia.setText(sharedPreferences.getString("contraseña", ""));
            // Esta linea marca el checkbox como activado
            checkboxInicio.setChecked(true);
        }

        // Esta línea detecta si se marca o desmarca el checkbox
        checkboxInicio.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Esta línea guarda el estado del checkbox si está activo o desactivado
            editor.putBoolean("recordar", isChecked);
            // Si se desactiva el checkbox, se eliminan los datos guardados
            if (!isChecked) {
                editor.remove("correo");
                editor.remove("contraseña");
            }
            editor.apply();
        });

        Button botonIniciar = view.findViewById(R.id.boton_inicioSesion);

        botonIniciar.setOnClickListener(v -> {
            String correo = gmail.getText().toString().trim();
            String paswoord = contrasenia.getText().toString().trim();
            // Validaciones para poder iniciar sesión
            boolean validacion = true;
            if (TextUtils.isEmpty(correo)) {
                layoutCorreoInicio.setError("El correo es obligatorio");
                validacion = false;
            } else if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                gmail.setError("Correo electrónico inválido");
                validacion = false;
            }
            if (TextUtils.isEmpty(paswoord)) {
                layoutContraseniaInicio.setError("La contraseña es obligatoria");
                validacion = false;
            } else if (paswoord.length() < 6) {
                contrasenia.setError("Debe tener al menos 6 caracteres");
                validacion = false;
            }

            if (validacion) {
                // aquí va tu código de login
                // Esta línea sirve para iniciar sesión con el correo y la contraseña creados en Firebase
                auth.signInWithEmailAndPassword(correo, paswoord)
                        .addOnSuccessListener(authResult -> {
                            // Este if sirve para que si el checkbox está marcado,
                            // se guarden los datos en el SharedPreferences
                            if (checkboxInicio.isChecked()) {
                                editor.putString("correo", correo);
                                editor.putString("contraseña", paswoord);
                                editor.putBoolean("recordar", true);
                                editor.apply();
                            }

                            Toast.makeText(getActivity(), "Sesión iniciada correctamente", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(getActivity(), PantallaPrincipal.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                             getActivity().finish();


                        })
                        .addOnFailureListener(e -> {
                            String errorCode = e.getMessage();
                            String mensaje;
                            // Comprueba el tipo de error y lo muestra por pantalla
                            if (errorCode.contains("password") || errorCode.contains("INVALID_LOGIN_CREDENTIALS")) {
                                mensaje = "Correo o contraseña incorrectos";
                            } else {
                                mensaje = "Error al iniciar sesión, inténtalo de nuevo";
                            }

                            Toast.makeText(getActivity(), mensaje, Toast.LENGTH_LONG).show();

                        });

            }
        });

        Button botonRegistro = view.findViewById(R.id.boton_registrarse);
        botonRegistro.setOnClickListener(v -> {
            ((MainActivity_IncioRegistro) getActivity()).loadFragment(new Fragmento_Registro());
        });

        Button botonTerminos = view.findViewById(R.id.boton_terminos);
        botonTerminos.setOnClickListener(v ->{
            // Coge el correo de inicio de sesion
            String correo = gmail.getText().toString().trim();
            // Crear un paquete para enviar datos
            Bundle bundle = new Bundle();
            // En esta linea mete el correo en el paquete
            bundle.putString("correo", correo);
            Fragmentos_Terminos terminos = new Fragmentos_Terminos();
            // Y en esta linea le asigna el paquete con el correo al fragmento
            terminos.setArguments(bundle);

            ((MainActivity_IncioRegistro) getActivity()).loadFragment(terminos);

        });

        boton_olvidasteContraseña= view.findViewById(R.id.boton_olvidaste);
        boton_olvidasteContraseña.setOnClickListener(v ->{
            ((MainActivity_IncioRegistro) getActivity()).loadFragment(new fragmentos_recuperacion_paswoord());
        });


        ImageButton botonVolver = view.findViewById(R.id.botonVolver);
        botonVolver.setOnClickListener(v -> {
            // Con esta linea vuelvo a la pantalla anterior.
            getParentFragmentManager().popBackStack();
        });

        return view;


    }




}

