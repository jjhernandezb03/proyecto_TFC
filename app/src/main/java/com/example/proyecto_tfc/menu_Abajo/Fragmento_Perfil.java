package com.example.proyecto_tfc.menu_Abajo;

import static android.content.Context.MODE_PRIVATE;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import com.example.proyecto_tfc.EleccionAcceso;
import com.example.proyecto_tfc.R;
import com.example.proyecto_tfc.menu_Abajo.perfil_misOutfits.PantallasOutfits;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * Fragmento encargado de gestionar el perfil del usuario.
 * Permite visualizar y modificar datos personales,
 * cambiar el modo oscuro y cerrar sesión.
 */
public class Fragmento_Perfil extends Fragment {

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private TextView txtNombrePerfil, txtCorreoPerfil;
    private TextView txtNombreOpcion, txtCorreoOpcion;


    // LinearLayout de los botones del perfil
    private LinearLayout btnCambiarNombre;
    private LinearLayout btnCerrarSesionPerfil;
     private LinearLayout btnVerOutfits;
    private LinearLayout btnHistorialCompras;

    private String idUsuario;

    public Fragmento_Perfil() {
        // Constructor vacío obligatorio
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_fragmento__perfil, container, false);

        // Inicialización Firebase
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        idUsuario = auth.getCurrentUser().getUid();
        // TextViews perfil
        txtNombrePerfil = view.findViewById(R.id.txtNombrePerfil);
        txtCorreoPerfil = view.findViewById(R.id.txtCorreoPerfil);
        // TextViews opciones para cambiar edl nombre
        txtNombreOpcion = view.findViewById(R.id.txtNombreOpcion);

        // Botones del perfil- son loss LineasLayout
        btnCambiarNombre = view.findViewById(R.id.btnCambiarNombre);
        btnCerrarSesionPerfil = view.findViewById(R.id.btnCerrarSesionPerfil);
        btnVerOutfits = view.findViewById(R.id.btnVerOutfits);
        btnHistorialCompras = view.findViewById(R.id.btnHistorialCompras);


        // Carga los datos del usuario
        cargarDatosUsuario();

        // boton para cambiar nombre - son LineasLayout
        btnCambiarNombre.setOnClickListener(v ->
                mostrarDialogCambiarNombre()
        );


        // boton para ir a la pantalla de ver Historial de compras
            btnHistorialCompras.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), PantallaHistorialCompras.class);
                intent.putExtra("desde", "perfil");
                startActivity(intent);
            });

        // boton para ir a la pantalla de mis outfits
        btnVerOutfits.setOnClickListener(v -> {
            // Navega a la pantalla de Mis Outfits
            Intent intent = new Intent(getActivity(), PantallasOutfits.class);
            startActivity(intent);
        });


        // boton para cerrar sesión - son LineasLayout
        btnCerrarSesionPerfil.setOnClickListener(v -> {
            auth.signOut();
            Intent intent = new Intent(getActivity(), EleccionAcceso.class);
            startActivity(intent);

            requireActivity().finish();
        });





        return view;
    }

    /**
     * Carga el nombre del usuario desde Firestore
     * y los muestra en pantalla.
     */
    public void cargarDatosUsuario() {

        db.collection("Usuarios")
                .document(idUsuario)
                .get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        String nombre = document.getString("nombre");
                        String correo = document.getString("correo");
                        // Cabecera perfil
                        txtNombrePerfil.setText(nombre);
                        txtCorreoPerfil.setText(correo);
                        // Opciones
                        txtNombreOpcion.setText(nombre);
                    }
                });
    }


    /**
     * Muestra un dialog para cambiar el nombre del usuario
     * y actualizarlo en Firestore.
     */
    public void mostrarDialogCambiarNombre() {

        EditText editNombre = new EditText(getContext());

        editNombre.setHint("Nuevo nombre");
        editNombre.setText(txtNombrePerfil.getText());

        new AlertDialog.Builder(getContext())
                .setTitle("Cambiar nombre")
                .setView(editNombre)

                .setPositiveButton("Guardar", (dialog, which) -> {

                    String nuevoNombre = editNombre
                            .getText()
                            .toString()
                            .trim();

                    if (nuevoNombre.isEmpty()) {

                        Toast.makeText(
                                getContext(),
                                "El nombre no puede estar vacío",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    // Actualiza nombre en Firestore
                    db.collection("Usuarios")
                            .document(idUsuario)
                            .update("nombre", nuevoNombre)
                            .addOnSuccessListener(unused -> {
                                txtNombrePerfil.setText(nuevoNombre);
                                txtNombreOpcion.setText(nuevoNombre);
                                Toast.makeText(getContext(), "Nombre actualizado correctamente",
                                        Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(getContext(), "Error al actualizar nombre",
                                        Toast.LENGTH_SHORT).show();
                            });
                })

                .setNegativeButton("Cancelar", null) .show();
    }



}