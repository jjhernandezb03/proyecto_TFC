/**
 * Fragmento_Registro.java
 *
 * Fragmento encargado del registro de nuevos usuarios. Valida los campos introducidos
 * y utiliza Firebase Authentication y Firestore para crear y guardar usuarios en la base de datos.
 *
 * Este fragmento recoge el nombre, correo y contraseña del usuario y lo guarda en Firebase Authentication
 * y Firestore bajo la colección "Usuarios".
 *
 * @author Jose Joaquín
 * @version 1.0
 */

package com.example.proyecto_tfc;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class Fragmento_Registro extends Fragment {


    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private TextInputLayout layoutNombre, layoutCorreo, layoutContraseña, layoutRepetirContraseña; //CAMBIAR ESTO
    private TextInputEditText nombre, correo, paswoord, repetirpaswoord;
    private Button botonRegistro;



    /**
     * Método que se ejecuta al crear la vista del fragmento.
     * Inicializa Firebase, los campos de entrada y define el comportamiento del botón de registro.
     *
     * @param inflater El objeto LayoutInflater que puede usarse para inflar cualquier vista en el fragmento.
     * @param container Si no es nulo, es el contenedor padre al que se adjuntará la vista del fragmento.
     * @param savedInstanceState Si no es nulo, este fragmento se está reconstruyendo desde un estado anterior.
     * @return La vista raíz del layout inflado para el fragmento.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_fragmento__registro, container, false);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        layoutNombre = view.findViewById(R.id.layoutNombre);
        layoutCorreo = view.findViewById(R.id.layoutCorreo);
        layoutContraseña = view.findViewById(R.id.layoutContraseña);
        layoutRepetirContraseña = view.findViewById(R.id.layoutRepetirContraseña);

        nombre = view.findViewById(R.id.editNombre);
        correo = view.findViewById(R.id.editCorreo);
        paswoord = view.findViewById(R.id.editContraseña);
        repetirpaswoord = view.findViewById(R.id.editRepetirContraseña);
        botonRegistro = view.findViewById(R.id.botonRegistro);

        botonRegistro.setOnClickListener(v -> {
            String name = nombre.getText().toString().trim();
            String gmail = correo.getText().toString().trim();
            String contraseña = paswoord.getText().toString().trim();
            String repetirContraseña = repetirpaswoord.getText().toString().trim();

            // Limpia errores anteriores antes de volver a validar
            layoutNombre.setError(null);
            layoutCorreo.setError(null);
            layoutContraseña.setError(null);
            layoutRepetirContraseña.setError(null);

            // Validaciones que se tienen que cumplir en los campos del XML para poder registrarse.
            // Se usan if independientes para que salten todos los errores a la vez si pulsas el botón de registrar.
            boolean validacion = true;

            // if con la validacion nombre
            if (TextUtils.isEmpty(name)) {
                layoutNombre.setError("El nombre es obligatorio");
                validacion = false;
            }
            // if-else if con las validaciones de correo y el de correo puesto correctamente
            if (TextUtils.isEmpty(gmail)) {
                layoutCorreo.setError("El correo es obligatorio");
                validacion = false;
            } else if (!Patterns.EMAIL_ADDRESS.matcher(gmail).matches()) {
                layoutCorreo.setError("Correo electrónico inválido");
                validacion = false;
            }
            // if-else if con las validaciones de contraseña y contraseña con al menos 6 caracteres
            if (TextUtils.isEmpty(contraseña)) {
                layoutContraseña.setError("La contraseña es obligatoria");
                validacion = false;
            } else if (contraseña.length() < 6) {
                layoutContraseña.setError("Debe tener al menos 6 caracteres");
                validacion = false;
            }
            // if con la contraseña repetida que no coincide
            if (!contraseña.equals(repetirContraseña)) {
                layoutRepetirContraseña.setError("Las contraseñas no coinciden");
                validacion = false;
            }

            if (validacion) {

                // La autentificacion de Firebase se utiliza para crear un Correo con su respectiva contraseña
                // En este caso pasa tambien el nombre del Usuario como un campo de texto.
                auth.createUserWithEmailAndPassword(gmail, contraseña)
                        .addOnCompleteListener(getActivity(), task -> {
                            if (task.isSuccessful()) {
                                Map<String, Object> usuario = new HashMap<>();
                                usuario.put("nombre", name);
                                usuario.put("correo", gmail);
                                usuario.put("contraseña", contraseña);
                                // Guarda el rol en Firestore, se crea automaticamente el campo en Firebase
                                // añade los roles para saber que son clientes
                                usuario.put("rol", "cliente");


                                // Aqui crea la collecion Usuarios y recoge los id de los Usuarios para saber cual es cual
                                // para asi con el set(Usuario) poderle añadir los datos seleccionado en el Firebase ,
                                // que este caso son el nombre , correo , contraseña y el rol , si todo sale correcto se inicia la pantalla de login
                                String idUsuario = task.getResult().getUser().getUid();
                                db.collection("Usuarios").document(idUsuario).set(usuario)
                                        .addOnSuccessListener(aVoid -> {
                                            Log.d("Firestore", "Usuario agregado correctamente");
                                            Toast.makeText(getActivity(), "¡Ya puedes iniciar sesión!", Toast.LENGTH_SHORT).show();
                                            ((MainActivity_IncioRegistro) getActivity()).loadFragment(new Fragmento_InicioSesion());
                                        })
                                        .addOnFailureListener(e -> {
                                            Log.w("Firestore", "Error al agregar el usuario", e);
                                            Toast.makeText(getActivity(), "Error al registrar el usuario", Toast.LENGTH_LONG).show();
                                        });
                            } else {

                                /* Este if tiene una instancia llamada FirebaseAuthUserCollisionException que sirve para que dos correos no
                                se repitan en firebase, y si el correo se repite salta este mensaje debajo del campo. */
                                if (task.getException() instanceof FirebaseAuthUserCollisionException) {
                                    layoutCorreo.setError("Este correo ya está registrado");
                                } else {
                                    Toast.makeText(getActivity(), "Error al registrar usuario", Toast.LENGTH_LONG).show();
                                }
                            }

                        });
            }
        });

        ImageButton botonVolver = view.findViewById(R.id.botonVolver);
        botonVolver.setOnClickListener(v -> {
            // Con esta linea vuelvo a la pantalla anterior.
            getParentFragmentManager().popBackStack();
        });

        return view;
    }
}