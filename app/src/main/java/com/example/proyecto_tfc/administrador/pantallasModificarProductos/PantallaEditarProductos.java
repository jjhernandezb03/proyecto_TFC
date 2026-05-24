package com.example.proyecto_tfc.administrador.pantallasModificarProductos;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.proyecto_tfc.R;
import com.example.proyecto_tfc.administrador.pantallasBorrarProductos.Pantalla_eleccionCategoria;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * Pantalla que permite al administrador modificar el nombre y precio de un producto.
 * La imagen y la categoría se muestran pero no se pueden editar.
 * Los datos del producto se reciben por Intent desde la pantalla anterior.
 */
public class PantallaEditarProductos extends AppCompatActivity {

    private FirebaseFirestore db;
    private String id;
    private String coleccion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pantalla_editar_productos);

        db = FirebaseFirestore.getInstance();

        // Recoge los datos del producto pasados por Intent
        id = getIntent().getStringExtra("id");
        coleccion = getIntent().getStringExtra("coleccion");
        String nombre = getIntent().getStringExtra("nombre");
        double precio = getIntent().getDoubleExtra("precio", 0.0);
        String categoria = getIntent().getStringExtra("categoria");
        String imagen = getIntent().getStringExtra("imagen");

        // Botón volver atrás
        findViewById(R.id.btnVolver).setOnClickListener(v ->
                getOnBackPressedDispatcher().onBackPressed()
        );

        // Muestra la imagen del producto con Glide - NO SE PUEDE EDITAR
        ImageView imgProducto = findViewById(R.id.imgProducto);
        if (imagen != null) {
            Glide.with(this)
                    .load(imagen)
                    .into(imgProducto);
        }

        // Muestra la categoría - NO SE PUEDE EDITAR
        TextView txtCategoria = findViewById(R.id.txtCategoriaEditar);
        txtCategoria.setText(categoria);

        // Carga el nombre actual en el campo editable
        TextInputEditText editNombre = findViewById(R.id.editNombre);
        editNombre.setText(nombre);

        // Carga el precio actual en el campo editable
        TextInputEditText editPrecio = findViewById(R.id.editPrecio);
        editPrecio.setText(String.valueOf(precio));

        // Botón guardar cambios
        Button btnGuardar = findViewById(R.id.btnGuardar);
        btnGuardar.setOnClickListener(v -> {
            String nuevoNombre = editNombre.getText().toString().trim();
            String precioStr = editPrecio.getText().toString().trim();

            // Valida que el nombre no esté vacío
            if (nuevoNombre.isEmpty()) {
                editNombre.setError("El nombre es obligatorio");
                return;
            }
            // Valida que el precio no esté vacío
            if (precioStr.isEmpty()) {
                editPrecio.setError("El precio es obligatorio");
                return;
            }
            double nuevoPrecio = Double.parseDouble(precioStr);

            // Actualiza el nombre y precio del producto en Firestore
            db.collection(coleccion)
                    .document(id)
                    .update("nombre", nuevoNombre, "precio", nuevoPrecio)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Producto actualizado", Toast.LENGTH_SHORT).show();
                        // Vuelve a la pantalla de elección de categoría cerrando esta y la lista
                        Intent intent = new Intent(this, Pantalla_eleccionCategoria.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        intent.putExtra("modo", "modificar");
                        startActivity(intent);
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Error al actualizar", Toast.LENGTH_SHORT).show()
                    );
        });
    }
}