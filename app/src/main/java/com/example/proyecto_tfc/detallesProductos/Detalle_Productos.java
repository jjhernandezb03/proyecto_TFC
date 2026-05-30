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
 *
 * Detalle_Productos.java
 *
 * Activity que muestra el detalle de un producto.
 * permite visualizar la información (nombre, categoría, precio, imagen)
 * y seleccionar una talla antes de añadir el producto al carrito.
 */
public class Detalle_Productos extends AppCompatActivity {

    private TextView nombreProducto, categoria, precio;
    private ImageView imagenProducto;
    private ImageView btnVolver;
    private ImageView botonFavorito;
    private boolean esFavorito = false;

    // id aleatorio que se guarda en firebase
    private String idFavorito = null;

    // variable que almacena la talla seleccionada por el usuario
    private String tallaSeleccionada = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_productos);

        nombreProducto = findViewById(R.id.nombreProducto);
        categoria = findViewById(R.id.categoriaProducto);
        precio = findViewById(R.id.precioProducto);
        imagenProducto = findViewById(R.id.productoImagen);
        btnVolver = findViewById(R.id.botonvolverDetalle);
        botonFavorito = findViewById(R.id.imagenFavoritos);

        Button btnS = findViewById(R.id.btnS);
        Button btnXS = findViewById(R.id.btnXS);
        Button btnM = findViewById(R.id.btnM);
        Button btnL = findViewById(R.id.btnL);
        Button btnXL = findViewById(R.id.btnXL);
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

        btnVolver.setOnClickListener(v ->
                getOnBackPressedDispatcher().onBackPressed()
        );

        // obtener usuario actual con el que se esta registrado
        String idUsuario = FirebaseAuth.getInstance().getCurrentUser().getUid();
        // comprobar si ya está en favorito el prodcuto
        // (favoritos es como se llama la subcoleccion donde guarda los productos el probador)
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

        // Botones de talla
        btnS.setOnClickListener(v -> {
            tallaSeleccionada = "S";
            seleccionarTalla(btnS, btnS, btnM, btnL, btnXL, btnXS);
        });

        btnXS.setOnClickListener(v -> {
            tallaSeleccionada = "XS";
            seleccionarTalla(btnXS, btnS, btnM, btnL, btnXL, btnXS);
        });

        btnM.setOnClickListener(v -> {
            tallaSeleccionada = "M";
            seleccionarTalla(btnM, btnS, btnM, btnL, btnXL, btnXS);
        });

        btnL.setOnClickListener(v -> {
            tallaSeleccionada = "L";
            seleccionarTalla(btnL, btnS, btnM, btnL, btnXL, btnXS);
        });

        btnXL.setOnClickListener(v -> {
            tallaSeleccionada = "XL";
            seleccionarTalla(btnXL, btnS, btnM, btnL, btnXL, btnXS);
        });

        // Boton para añadir al carrito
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

            db.collection("Usuarios")
                    .document(idUsuario)
                    .collection("compras")
                    .add(producto)
                    .addOnSuccessListener(doc -> {

                        String id = doc.getId();
                        doc.update("id", id);
                        Toast.makeText(this, "añadido al carrito", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "error al añadir", Toast.LENGTH_SHORT).show()
                    );
        });

        botonFavorito.setOnClickListener(v -> {

            FirebaseFirestore db = FirebaseFirestore.getInstance();
            Map<String, Object> productoFav = new HashMap<>();
            productoFav.put("nombre", nombre);
            productoFav.put("categoria", categoriaProducto);
            productoFav.put("precio", precioProducto);
            productoFav.put("imagen", imagenUrl);

            // cambiar estado del favorito true = añadido false = eliminado
            esFavorito = !esFavorito;

            if (esFavorito) {

                // guardar el producto en la subcolección favoritos del usuario
                db.collection("Usuarios")
                        .document(idUsuario)
                        .collection("favoritos")
                        .add(productoFav)
                        .addOnSuccessListener(doc -> {

                            // guardar el id generado por firebase
                            idFavorito = doc.getId();
                            Toast.makeText(this, "añadido al probador 👕", Toast.LENGTH_SHORT).show();

                            // actualizar icono del corazón al icono del la camsieta en negro
                            actualizarIcono();
                        });

            } else {

                if (idFavorito != null) {

                    // eliminar el documento de firebase usando su id
                    db.collection("Usuarios")
                            .document(idUsuario)
                            .collection("favoritos")
                            .document(idFavorito)
                            .delete()
                            .addOnSuccessListener(unused -> {

                                idFavorito = null;
                                Toast.makeText(this, "quitado del probador 👕", Toast.LENGTH_SHORT).show();

                                // actualizar icono de la camiseta en blanco
                                actualizarIcono();
                            });
                }
            }
        });
    }

    // Acutaliza el icono del la camiseta (icono que añade o quita en el probador)
    public void actualizarIcono() {
        if (esFavorito) {
            botonFavorito.setImageResource(R.drawable.probador_negro);
        } else {
            botonFavorito.setImageResource(R.drawable.probador_trasparente);
        }
    }

    // seleccion de talla
    public void seleccionarTalla(Button seleccionada, Button... todas) {

        for (Button b : todas) {
            b.setBackgroundTintList(getColorStateList(R.color.grey));
        }

        seleccionada.setBackgroundTintList(getColorStateList(R.color.orange));
    }
}