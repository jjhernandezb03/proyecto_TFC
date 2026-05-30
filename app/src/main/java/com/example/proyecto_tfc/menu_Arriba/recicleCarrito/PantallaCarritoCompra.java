package com.example.proyecto_tfc.menu_Arriba.recicleCarrito;

import static androidx.core.content.ContentProviderCompat.requireContext;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;

import com.example.proyecto_tfc.R;
import com.example.proyecto_tfc.recicle.Producto;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * PantallaCarritoCompra.java
 *
 * Activity que muestra la pantalla del carrito de compras del usuario.
 * Se encarga de cargar los productos desde Firestore, mostrarlos en un RecyclerView
 * y permitir eliminar productos del carrito.
 */
@SuppressLint({"MissingInflatedId", "LocalSuppress"})
public class PantallaCarritoCompra extends AppCompatActivity implements AdaptadorProductoCarrito.OnItemClickListener {

    private RecyclerView recyclerView;
    private AdaptadorProductoCarrito adapter;
    private List<Producto> listaProductos;
    private FirebaseFirestore db;
    private String idUsuario;
    private TextView txtSubtotal, txtTotal;
    private ImageView btnVolver;
    private Button simularPago;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pantalla_carrito_compra);


        recyclerView = findViewById(R.id.recyclerCesta);
        txtSubtotal = findViewById(R.id.txtSubtotal);
        txtTotal = findViewById(R.id.txtTotal);
        btnVolver = findViewById(R.id.btnVolver);
        simularPago=findViewById(R.id.btnComprar);

        // Botón para volver a la pantalla anterior
        btnVolver.setOnClickListener(v ->
                getOnBackPressedDispatcher().onBackPressed()
        );


        listaProductos = new ArrayList<>();
        db = FirebaseFirestore.getInstance();

        idUsuario = FirebaseAuth.getInstance().getCurrentUser().getUid();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Carga inicial del carrito desde Firestore
        cargarCarrito();



        //Simulacion del boton de pagar , boton que al puslar abre un dialogo

        simularPago.setOnClickListener(v -> {

            // Crea el constructor del diálogo
            AlertDialog.Builder builder = new AlertDialog.Builder(this);

            // Infla el XML del diálogo para poder usarlo como vista
            View dialogView = LayoutInflater.from(this).inflate(R.layout.dialogo_simulacion_pago, null);
            builder.setView(dialogView);

            // Recoge los campos del XML para poder leerlos y validarlos
            EditText edtNombre = dialogView.findViewById(R.id.nombreDialogo);
            EditText edtCalle = dialogView.findViewById(R.id.calleDialogo);

            // Recoge el correo del usuario que tiene la sesión iniciada
            String correo = FirebaseAuth.getInstance().getCurrentUser().getEmail();

            // Ponemos null en el botón positivo para que NO se cierre automáticamente
            // al pulsarlo, así podemos validar primero los campos
            builder.setPositiveButton("Confirmar pago", null);
            builder.setNegativeButton("Cancelar", null);

            // Crea y muestra el diálogo en pantalla
            AlertDialog dialog = builder.create();
            dialog.show();


            // Muestra el correo del usuario para que sepa a qué cuenta va la confirmación
            TextView txtCorreoDialogo = dialogView.findViewById(R.id.txtCorreoDialogo);
            txtCorreoDialogo.setText("CORREO: " +correo);

            // Sobreescribimos el botón de confirmar para controlar cuando se cierra
            // Si no hacemos esto el diálogo se cerraría aunque los campos estén vacíos
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {

                // Recoge el texto de cada campo eliminando espacios al inicio y al final
                String nombre = edtNombre.getText().toString().trim();
                String calle = edtCalle.getText().toString().trim();

                // Si el nombre está vacío muestra el error
                if (nombre.isEmpty()) {
                    edtNombre.setError("El nombre es obligatorio");
                    return;
                }

                // Si la dirección está vacía muestra el error
                if (calle.isEmpty()) {
                    edtCalle.setError("La dirección es obligatoria");
                    return;
                }

                // Cerramos el diálogo y abrimos la pantalla de splash de pago
                dialog.dismiss();

                // Mueve cada producto del carrito al historial y luego lo borra
                db.collection("Usuarios")
                        .document(idUsuario)
                        .collection("compras")
                        .get()
                        .addOnSuccessListener(snapshot -> {
                            for (QueryDocumentSnapshot doc : snapshot) {

                                // Coge los datos del producto y añade la fecha actual
                                Map<String, Object> datos = new HashMap<>(doc.getData());
                                // Timestamp guarda la fecha y hora actual de Firebase
                                datos.put("fechaCompra", Timestamp.now());
                                // Guarda el correo del usuario logueado
                                datos.put("correo", correo);


                                // Guarda el producto en el historial
                                db.collection("Usuarios")
                                        .document(idUsuario)
                                        .collection("historial")
                                        .add(datos);

                                // Borra el producto del carrito
                                doc.getReference().delete();
                            }

                            Intent intent = new Intent(PantallaCarritoCompra.this, Splash_Pago.class);
                            startActivity(intent);
                        });
            });
        });


    }


    /**
     * Carga los productos del carrito desde Firestore.
     * Lee la subcolección "compras" del usuario actual.
     */
    public void cargarCarrito() {

        db.collection("Usuarios")
                .document(idUsuario)
                .collection("compras")
                .get()
                .addOnSuccessListener(snapshot -> {
                    // Limpia la lista antes de volver a cargar datos
                    listaProductos.clear();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        Producto p = doc.toObject(Producto.class);

                        // Guarda el ID del documento para poder eliminarlo después
                        p.setId(doc.getId());

                        listaProductos.add(p);
                    }
                    // Inicializa o actualiza el adaptador del RecyclerView
                    if (adapter == null) {
                        adapter = new AdaptadorProductoCarrito(listaProductos, this);
                        recyclerView.setAdapter(adapter);
                    } else {
                        adapter.notifyDataSetChanged();
                    }
                    // Recalcula los totales del carrito
                    actualizarTotales();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error al cargar carrito", Toast.LENGTH_SHORT).show();
                    System.out.println("ERROR FIREBASE: " + e.getMessage());
                });
    }

    /**
     * Calcula el subtotal y total del carrito sumando los precios de los productos.
     */
    public void actualizarTotales() {
        double total = 0;
        for (Producto p : listaProductos) {
            total += p.getPrecio();
        }
        txtSubtotal.setText(String.format("%.2f€", total));
        txtTotal.setText(String.format("%.2f€", total));
    }

    @Override
    public boolean onCreateOptionsMenu(MenuItem menu) {
        return false;
    }

    /**
     * Método requerido por la interfaz AdaptadorProductoCarrito.OnItemClickListener.
     * Actualmente no se utiliza en esta pantalla.
     * Se mantiene únicamente por compatibilidad con el adaptador.
     */
    @Override
    public void onItemClick(Producto producto) {}

    /**
     * Elimina un producto del carrito tanto de Firestore como de la lista local.
     */
    @Override
    public void onEliminarClick(Producto producto) {

        db.collection("Usuarios")
                .document(idUsuario)
                .collection("compras")
                .document(producto.getId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    // Elimina el producto de la lista local
                    listaProductos.remove(producto);
                    // Actualiza la interfaz
                    adapter.notifyDataSetChanged();
                    // Recalcula totales
                    actualizarTotales();

                    Toast.makeText(this, "Eliminado", Toast.LENGTH_SHORT).show();
                });
    }
}