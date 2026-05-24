package com.example.proyecto_tfc.administrador.pantallasBorrarProductos;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyecto_tfc.R;
import com.example.proyecto_tfc.administrador.pantallasModificarProductos.PantallaEditarProductos;
import com.example.proyecto_tfc.recicle.Producto;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla que muestra la lista de productos de una categoría
 * para que el administrador pueda borrarlos o modificarlos.
 * Tiene buscador en tiempo real y según el modo:
 * - modo "borrar"    → muestra botón papelera y confirma antes de borrar
 * - modo "modificar" → al pulsar el producto abre la pantalla de edición
 */
public class ListaBorrarProductos extends AppCompatActivity {

    private RecyclerView recycler;
    private AdaptadorBorrardor adaptador;
    private List<Producto> lista = new ArrayList<>();
    private FirebaseFirestore db;
    private String coleccion;
    private String modo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_borrar_productos);

        db = FirebaseFirestore.getInstance();

        // Recoge la colección y el modo que vienen de la pantalla anterior
        coleccion = getIntent().getStringExtra("coleccion");
        // Recoge el modo que viene del panel - modo borrar o modo editar
        // y segun el modo se puede borrar o se quita el borrador para poder editar
        modo = getIntent().getStringExtra("modo");

        // Cambia el título según el modo
        TextView txtTitulo = findViewById(R.id.txtTituloCategoria);
        if ("modificar".equals(modo)) {
            txtTitulo.setText("Modificar -  " + coleccion);
        } else {
            txtTitulo.setText("Borrar -  " + coleccion);
        }

        // Botón volver atrás
        findViewById(R.id.btnVolver).setOnClickListener(v ->
                getOnBackPressedDispatcher().onBackPressed()
        );

        // Configura el RecyclerView según el modo
        recycler = findViewById(R.id.recyclerBorrar);
        recycler.setLayoutManager(new LinearLayoutManager(this));

        if ("modificar".equals(modo)) {
            // En modo modificar al pulsar abre la pantalla de edición
            adaptador = new AdaptadorBorrardor(lista, this::abrirEditar, modo);
        } else {
            // En modo borrar al pulsar muestra el diálogo de confirmación
            adaptador = new AdaptadorBorrardor(lista, this::confirmarBorrar, modo);
        }

        recycler.setAdapter(adaptador);

        // Carga los productos de la colección seleccionada
        cargarProductos();

        // Buscador que filtra en tiempo real por nombre
        SearchView buscador = findViewById(R.id.buscadorBorrar);
        buscador.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adaptador.filtrar(newText);
                return true;
            }
        });
    }

    /**
     * Carga los productos de la colección seleccionada desde Firestore
     * y los muestra en el RecyclerView.
     */
    private void cargarProductos() {
        db.collection(coleccion)
                .get()
                .addOnSuccessListener(query -> {
                    lista.clear();
                    for (DocumentSnapshot doc : query) {
                        Producto p = doc.toObject(Producto.class);
                        if (p != null) {
                            p.setId(doc.getId());
                            p.setCollection(coleccion);
                            lista.add(p);
                        }
                    }
                    adaptador.notifyDataSetChanged();
                    // Aqui actualiza la lista del buscador
                    adaptador.actualizarOriginal(lista);
                });
    }

    /**
     * Abre la pantalla de edición pasándole los datos del producto seleccionado.
     * Se usa cuando el modo es "modificar".
     *
     * @param producto Producto que se quiere modificar.
     */
    public void abrirEditar(Producto producto) {
        Intent intent = new Intent(this, PantallaEditarProductos.class);
        intent.putExtra("id", producto.getId());
        intent.putExtra("nombre", producto.getNombre());
        intent.putExtra("precio", producto.getPrecio());
        intent.putExtra("categoria", producto.getCategoria());
        intent.putExtra("imagen", producto.getImagen());
        intent.putExtra("coleccion", coleccion);
        startActivity(intent);
    }

    /**
     * Muestra un diálogo de confirmación antes de borrar el producto.
     * Si el administrador confirma, elimina el producto de Firestore
     * y lo quita de la lista en pantalla.
     * Se usa cuando el modo es "borrar".
     *
     * @param producto Producto que se quiere borrar.
     */
    public void confirmarBorrar(Producto producto) {
        new AlertDialog.Builder(this)
                .setTitle("¿Borrar producto?")
                .setMessage("¿Estás seguro de que quieres borrar \"" + producto.getNombre() + "\"?")
                .setPositiveButton("Sí, borrar", (dialog, which) -> {
                    // Borra el producto de Firestore
                    db.collection(coleccion)
                            .document(producto.getId())
                            .delete()
                            .addOnSuccessListener(unused -> {
                                // Aqui lo quita de la lista en pantalla
                                lista.remove(producto);
                                // Aqui actualiza la lista del buscador
                                adaptador.actualizarOriginal(lista);
                                adaptador.notifyDataSetChanged();
                            });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}