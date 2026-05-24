package com.example.proyecto_tfc.detallesProductos;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.proyecto_tfc.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Activity que muestra el detalle de un perfume.
 * No tiene tallas ni botón de añadir al probador.
 * Solo muestra la información y permite añadir al carrito directamente.
 */
public class Detalle_Perfume extends AppCompatActivity {

    private TextView nombreProducto, categoria, precio;
    private ImageView imagenProducto, btnVolver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_perfume);

        nombreProducto = findViewById(R.id.nombreProducto);
        categoria = findViewById(R.id.categoriaProducto);
        precio = findViewById(R.id.precioProducto);
        imagenProducto = findViewById(R.id.productoImagen);
        btnVolver = findViewById(R.id.botonvolverDetalle);

        // Recoge los datos del producto pasados desde la pantalla principal
        String nombre = getIntent().getStringExtra("nombre");
        String categoriaProducto = getIntent().getStringExtra("categoria");
        double precioProducto = getIntent().getDoubleExtra("precio", 0.0);
        String imagenUrl = getIntent().getStringExtra("imagen");

        // Muestra los datos en la pantalla
        nombreProducto.setText(nombre);
        categoria.setText(categoriaProducto);
        precio.setText(String.format("%.2f€", precioProducto));

        if (imagenUrl != null) {
            Glide.with(this).load(imagenUrl).into(imagenProducto);
        }

        // Botón para volver atrás
        btnVolver.setOnClickListener(v ->
                getOnBackPressedDispatcher().onBackPressed()
        );

        // Botón para añadir al carrito
        Button btnCarrito = findViewById(R.id.botonreservar);
        btnCarrito.setOnClickListener(v -> {

            String idUsuario = FirebaseAuth.getInstance().getCurrentUser().getUid();
            FirebaseFirestore db = FirebaseFirestore.getInstance();

            Map<String, Object> producto = new HashMap<>();
            producto.put("nombre", nombre);
            producto.put("categoria", categoriaProducto);
            producto.put("precio", precioProducto);
            producto.put("imagen", imagenUrl);

            // Guarda en la subcolección compras del usuario
            db.collection("Usuarios")
                    .document(idUsuario)
                    .collection("compras")
                    .add(producto)
                    .addOnSuccessListener(doc -> {
                        doc.update("id", doc.getId());
                        Toast.makeText(this, "Añadido al carrito", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Error al añadir", Toast.LENGTH_SHORT).show()
                    );
        });
    }
}