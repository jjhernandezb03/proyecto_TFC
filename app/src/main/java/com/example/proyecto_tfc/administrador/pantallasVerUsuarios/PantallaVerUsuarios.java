package com.example.proyecto_tfc.administrador.pantallasVerUsuarios;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyecto_tfc.R;
import com.example.proyecto_tfc.administrador.pantallasVerUsuarios.AdaptadorUsuarios;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla que muestra la lista de usuarios con rol "cliente".
 * Carga el nombre y correo de cada usuario desde Firestore
 * y los muestra en un RecyclerView.
 */
public class PantallaVerUsuarios extends AppCompatActivity {

    private RecyclerView recycler;
    private AdaptadorUsuarios adaptador;
    private List<String> listaNombres = new ArrayList<>();
    private List<String> listaCorreos = new ArrayList<>();
    private FirebaseFirestore db;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pantalla_ver_usuarios);

        db = FirebaseFirestore.getInstance();

        // Botón volver atrás
        findViewById(R.id.btnVolver).setOnClickListener(v ->
                getOnBackPressedDispatcher().onBackPressed()
        );

        // Configura el RecyclerView
        recycler = findViewById(R.id.recyclerUsuarios);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adaptador = new AdaptadorUsuarios(listaNombres, listaCorreos);
        recycler.setAdapter(adaptador);

        // Carga los usuarios desde Firestore
        cargarUsuarios();
    }

    /**
     * Consulta Firestore y carga el nombre y correo de todos los usuarios
     * con rol "cliente" en el RecyclerView.
     * whereEqualTo filtra solo los documentos donde el campo "rol" sea igual a "cliente".
     */
    public void cargarUsuarios() {
        db.collection("Usuarios")
                .whereEqualTo("rol", "cliente")
                .get()
                .addOnSuccessListener(query -> {
                    for (DocumentSnapshot doc : query) {
                        String nombre = doc.getString("nombre");
                        String correo = doc.getString("correo");
                        listaNombres.add(nombre != null ? nombre : "Sin nombre");
                        listaCorreos.add(correo != null ? correo : "Sin correo");
                    }
                    adaptador.notifyDataSetChanged();
                });
    }
}