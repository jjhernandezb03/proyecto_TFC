package com.example.proyecto_tfc.menu_Abajo;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyecto_tfc.PantallaPrincipal;
import com.example.proyecto_tfc.R;
import com.example.proyecto_tfc.menu_Arriba.recicleCarrito.AdaptadorProductoCarrito;
import com.example.proyecto_tfc.recicle.Producto;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * PantallaHistorialCompras.java
 *
 * Pantalla que muestra el historial de compras del usuario.
 * Carga los productos de la subcolección "historial" de Firestore
 * ordenados por fecha de compra de más reciente a más antiguo.
 * Reutiliza el AdaptadorProductoCarrito en modoHistorial para
 * ocultar el botón eliminar y mostrar la fecha de compra.
 */
public class PantallaHistorialCompras extends AppCompatActivity implements AdaptadorProductoCarrito.OnItemClickListener {

    private RecyclerView recycler;
    private AdaptadorProductoCarrito adapter;
    private List<Producto> listaHistorial = new ArrayList<>();
    private FirebaseFirestore db;
    private String idUsuario;
    private String desdeDondeMeterse;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pantalla_historial_compras);

        db = FirebaseFirestore.getInstance();
        idUsuario = FirebaseAuth.getInstance().getCurrentUser().getUid();



        desdeDondeMeterse = getIntent().getStringExtra("desde");
        // Botón para volver atrás
        findViewById(R.id.btnVolver).setOnClickListener(v -> {
            if ("pago".equals(desdeDondeMeterse)) {
                // Si viene del pago va a la pantalla principal
                Intent intent = new Intent(this,PantallaPrincipal.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            } else {
                // Si viene del perfil vuelve atrás normalmente
                getOnBackPressedDispatcher().onBackPressed();
            }
        });

        // Configura el RecyclerView con el adaptador en modoHistorial = true
        // Esto hace que el adaptador oculte el botón eliminar y muestre
        // la fecha de compra arriba de cada producto

        recycler = findViewById(R.id.recyclerHistorial);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdaptadorProductoCarrito(listaHistorial, this, true);
        recycler.setAdapter(adapter);

        // Carga el historial desde Firestore
        cargarHistorial();
    }

    /**
     * Carga los productos del historial desde Firestore.
     * Los ordena por fecha de compra de más reciente a más antiguo.
     * Usa doc.toObject(Producto.class) para que Firestore mapee
     * la fechaCompra automáticamente al campo Date de la clase Producto.
     */
    public void cargarHistorial() {
        db.collection("Usuarios")
                .document(idUsuario)
                .collection("historial")
                // Esta linea ordena por fechaCompra de más reciente a más antiguo
                .orderBy("fechaCompra", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(query -> {
                    listaHistorial.clear();
                    for (QueryDocumentSnapshot doc : query) {
                        Producto p = doc.toObject(Producto.class);
                        listaHistorial.add(p);
                    }
                    adapter.notifyDataSetChanged();
                });
    }

    /**
     * No se usa en el historial, se mantiene por compatibilidad con el adaptador.
     */
    @Override
    public void onItemClick(Producto producto) {}

    /**
     * No se usa en el historial, se mantiene por compatibilidad con el adaptador.
     */
    @Override
    public void onEliminarClick(Producto producto) {}

    /**
     * No se usa en el historial, se mantiene por compatibilidad con el adaptador.
     */
    @Override
    public boolean onCreateOptionsMenu(MenuItem menu) {
        return false;
    }
}