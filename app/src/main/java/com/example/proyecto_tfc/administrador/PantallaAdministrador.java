package com.example.proyecto_tfc.administrador;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.proyecto_tfc.EleccionAcceso;
import com.example.proyecto_tfc.R;
import com.example.proyecto_tfc.administrador.pantallasBorrarProductos.Pantalla_eleccionCategoria;
import com.example.proyecto_tfc.administrador.pantallasNuevoProductos.PantallaNuevoProducto;
import com.example.proyecto_tfc.administrador.pantallasVerUsuarios.PantallaVerUsuarios;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;


/**
 * PantallaAdministrador.java
 *
 * Activity principal del panel de administración de la aplicación.
 *
 * Esta clase muestra un resumen general del sistema y permite al administrador
 * gestionar las principales funcionalidades del backend de la aplicación.
 *
 * Entre sus funciones principales se incluyen:
 * - Mostrar el número total de usuarios registrados con rol de cliente.
 * - Mostrar el número total de productos disponibles en la aplicación.
 * - Acceder a la pantalla de creación de nuevos productos.
 * - Acceder a la gestión de productos para eliminar o modificar.
 * - Visualizar la lista de usuarios registrados.
 * - Cerrar la sesión del administrador y volver a la pantalla de acceso.
 *
 * Los datos se obtienen en tiempo real desde Firebase Firestore,
 * realizando consultas a las distintas colecciones de la base de datos.
 *
 */

public class PantallaAdministrador extends AppCompatActivity {



    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pantalla_administrador);

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        TextView txtTotalUsuarios = findViewById(R.id.txtTotalUsuarios);
        TextView txtTotalProductos = findViewById(R.id.txtTotalProductos);


        // Cuenta todos los usuarios que tenga en rol de clientes.
        db.collection("Usuarios")
                // con el where filtro los documentos donde el campo rol sea igual a cliente
                .whereEqualTo("rol", "cliente")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    txtTotalUsuarios.setText(String.valueOf(querySnapshot.size()));
                });

        // Cuenta todos los productos que tiene la aplicacion de las tres colecciones
        db.collection("Ropa").get().addOnSuccessListener(ropa -> {
            db.collection("Calzado").get().addOnSuccessListener(calzado -> {
                db.collection("Perfume").get().addOnSuccessListener(perfume -> {
                    int total = ropa.size() + calzado.size() + perfume.size();
                    txtTotalProductos.setText(String.valueOf(total));
                });
            });
        });

        // Este boton sirve para ir a la pantalla de añadir productos
        LinearLayout btnAnadirProducto = findViewById(R.id.btnAnadirProducto);
        btnAnadirProducto.setOnClickListener(view -> {
            Intent intent = new Intent(PantallaAdministrador.this , PantallaNuevoProducto.class);
            startActivity(intent);


        });

        // Este botón abre la pantalla de selección de categoría para borrar productos
        LinearLayout btnBorrarProducto = findViewById(R.id.btnBorrarProducto);
        btnBorrarProducto.setOnClickListener(view -> {
            Intent intent = new Intent(PantallaAdministrador.this, Pantalla_eleccionCategoria.class);
            intent.putExtra("modo", "borrar");
            startActivity(intent);
        });

        // Este botón abre la pantalla de selección de categoría para modificar productos
        LinearLayout btnModificarProducto = findViewById(R.id.btnModificarProducto);
        btnModificarProducto.setOnClickListener(view -> {
            Intent intent = new Intent(PantallaAdministrador.this, Pantalla_eleccionCategoria.class);
            intent.putExtra("modo", "modificar");
            startActivity(intent);
        });



        // Este botón abre la pantalla de ver usuarios
        LinearLayout btnVerUsuarios = findViewById(R.id.btnVerUsuarios);
        btnVerUsuarios.setOnClickListener(view -> {
            Intent intent = new Intent(PantallaAdministrador.this, PantallaVerUsuarios.class);
            startActivity(intent);
        });



        // Cierra la sesión del administrador y vuelve a la pantalla de login
        LinearLayout btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        btnCerrarSesion.setOnClickListener(view -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(PantallaAdministrador.this, EleccionAcceso.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });



    }
}