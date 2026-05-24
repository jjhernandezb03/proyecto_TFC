package com.example.proyecto_tfc.detallesProductos;

import android.annotation.SuppressLint;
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
 * Activity que muestra el detalle de un calzado.
 * Tallas numéricas: 36, 37, 38, 40, 41, 42, 43
 */
public class Detalle_Calzado extends AppCompatActivity {

    private TextView nombreProducto, categoria, precio;
    private ImageView imagenProducto, btnVolver, botonFavorito;
    private boolean esFavorito = false;
    private String idFavorito = null;
    // Variable que almacena la talla seleccionada por el usuario
    private String tallaSeleccionada = "";

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_calzado);

        nombreProducto = findViewById(R.id.nombreProducto);
        categoria = findViewById(R.id.categoriaProducto);
        precio = findViewById(R.id.precioProducto);
        imagenProducto = findViewById(R.id.productoImagen);
        btnVolver = findViewById(R.id.botonvolverDetalle);
        botonFavorito = findViewById(R.id.imagenFavoritos);

        // Botones de talla numérica
        Button talla36 = findViewById(R.id.btn36);
        Button talla37 = findViewById(R.id.btn37);
        Button talla38 = findViewById(R.id.btn38);
        Button talla40 = findViewById(R.id.btn40);
        Button talla41 = findViewById(R.id.btn41);
        Button talla42 = findViewById(R.id.btn42);
        Button talla43 = findViewById(R.id.btn43);

        Button btnCarrito = findViewById(R.id.botonreservar);

        String nombre = getIntent().getStringExtra("nombre");
        String categoriaProducto = getIntent().getStringExtra("categoria");
        double precioProducto = getIntent().getDoubleExtra("precio", 0.0);
        String imagenUrl = getIntent().getStringExtra("imagen");

        nombreProducto.setText(nombre);
        categoria.setText(categoriaProducto);
        precio.setText(String.format("%.2f€", precioProducto));

        if (imagenUrl != null) {
            Glide.with(this).load(imagenUrl).into(imagenProducto);
        }

        // Botón volver atrás
        btnVolver.setOnClickListener(v ->
                getOnBackPressedDispatcher().onBackPressed()
        );

        // Obtiene el usuario actual logueado
        String idUsuario = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // Comprueba si el producto ya está en favoritos del probador
        FirebaseFirestore.getInstance()
                .collection("Usuarios")
                .document(idUsuario)
                .collection("favoritos")
                .whereEqualTo("nombre", nombre)
                .get()
                .addOnSuccessListener(query -> {
                    if (!query.isEmpty()) {
                        esFavorito = true;
                        idFavorito = query.getDocuments().get(0).getId();
                    } else {
                        esFavorito = false;
                        idFavorito = null;
                    }
                    actualizarIcono();
                });

        // Botones de talla numérica con selección
        talla36.setOnClickListener(v -> { tallaSeleccionada = "36"; seleccionarTalla(talla36, talla36, talla37, talla38, talla40, talla41, talla42, talla43); });
        talla37.setOnClickListener(v -> { tallaSeleccionada = "37"; seleccionarTalla(talla37, talla36, talla37, talla38, talla40, talla41, talla42, talla43); });
        talla38.setOnClickListener(v -> { tallaSeleccionada = "38"; seleccionarTalla(talla38, talla36, talla37, talla38, talla40, talla41, talla42, talla43); });
        talla40.setOnClickListener(v -> { tallaSeleccionada = "40"; seleccionarTalla(talla40, talla36, talla37, talla38, talla40, talla41, talla42, talla43); });
        talla41.setOnClickListener(v -> { tallaSeleccionada = "41"; seleccionarTalla(talla41, talla36, talla37, talla38, talla40, talla41, talla42, talla43); });
        talla42.setOnClickListener(v -> { tallaSeleccionada = "42"; seleccionarTalla(talla42, talla36, talla37, talla38, talla40, talla41, talla42, talla43); });
        talla43.setOnClickListener(v -> { tallaSeleccionada = "43"; seleccionarTalla(talla43, talla36, talla37, talla38, talla40, talla41, talla42, talla43); });

        // Botón añadir al carrito
        btnCarrito.setOnClickListener(v -> {
            if (tallaSeleccionada.isEmpty()) {
                Toast.makeText(this, "Selecciona una talla", Toast.LENGTH_SHORT).show();
                return;
            }
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            Map<String, Object> producto = new HashMap<>();
            producto.put("nombre", nombre);
            producto.put("categoria", categoriaProducto);
            producto.put("precio", precioProducto);
            producto.put("imagen", imagenUrl);
            producto.put("talla", tallaSeleccionada);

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

        // Botón añadir/quitar del probador
        botonFavorito.setOnClickListener(v -> {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            Map<String, Object> productoFav = new HashMap<>();
            productoFav.put("nombre", nombre);
            productoFav.put("categoria", categoriaProducto);
            productoFav.put("precio", precioProducto);
            productoFav.put("imagen", imagenUrl);

            // Cambia el estado del favorito
            esFavorito = !esFavorito;

            if (esFavorito) {
                // Guarda en la subcolección favoritos del usuario
                db.collection("Usuarios")
                        .document(idUsuario)
                        .collection("favoritos")
                        .add(productoFav)
                        .addOnSuccessListener(doc -> {
                            idFavorito = doc.getId();
                            Toast.makeText(this, "Añadido al probador 👕", Toast.LENGTH_SHORT).show();
                            actualizarIcono();
                        });
            } else {
                if (idFavorito != null) {
                    // Elimina de la subcolección favoritos usando su id
                    db.collection("Usuarios")
                            .document(idUsuario)
                            .collection("favoritos")
                            .document(idFavorito)
                            .delete()
                            .addOnSuccessListener(unused -> {
                                idFavorito = null;
                                Toast.makeText(this, "Quitado del probador 👕", Toast.LENGTH_SHORT).show();
                                actualizarIcono();
                            });
                }
            }
        });
    }

    // Actualiza el icono del probador según si está añadido o no
    public void actualizarIcono() {
        if (esFavorito) {
            botonFavorito.setImageResource(R.drawable.probador_negro);
        } else {
            botonFavorito.setImageResource(R.drawable.probador_trasparente);
        }
    }

    // Selección de talla numérica
    public void seleccionarTalla(Button seleccionada, Button... todas) {
        for (Button b : todas) {
            b.setBackgroundTintList(getColorStateList(R.color.grey));
        }
        seleccionada.setBackgroundTintList(getColorStateList(R.color.orange));
    }
}