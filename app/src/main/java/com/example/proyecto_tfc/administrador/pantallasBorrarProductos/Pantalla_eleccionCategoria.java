package com.example.proyecto_tfc.administrador.pantallasBorrarProductos;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.example.proyecto_tfc.PantallaPrincipal;
import com.example.proyecto_tfc.R;

/**
 * Pantalla de selección de categoría para borrar productos.
 * El administrador elige entre Ropa, Calzado o Perfume
 * y se abre la lista de productos de esa categoría.
 */
public class Pantalla_eleccionCategoria extends AppCompatActivity {

    private String modo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pantalla_eleccion_categoria);

        // Recoge el modo que viene del panel - modo borrar o modo editar
        // y segun el modo se puede borrar o se quita el borrador para poder editar
        modo = getIntent().getStringExtra("modo");

        // Botón volver atrás
        findViewById(R.id.btnVolver).setOnClickListener(v ->
                getOnBackPressedDispatcher().onBackPressed()
        );

        // Abre la lista de productos de Ropa
        LinearLayout btnCategRopa = findViewById(R.id.btnCategRopa);
        btnCategRopa.setOnClickListener(v -> abrirLista("Ropa"));

        // Abre la lista de productos de Calzado
        LinearLayout btnCategCalzado = findViewById(R.id.btnCategCalzado);
        btnCategCalzado.setOnClickListener(v -> abrirLista("Calzado"));

        // Abre la lista de productos de Perfume
        LinearLayout btnCategPerfume = findViewById(R.id.btnCategPerfume);
        btnCategPerfume.setOnClickListener(v -> abrirLista("Perfume"));
    }

    /**
     * Abre la pantalla de lista de productos para borrar,
     * pasándole la colección seleccionada por el administrador.
     *
     * @param coleccion Nombre de la colección de Firestore ("Ropa", "Calzado" o "Perfume").
     */
    public void abrirLista(String coleccion) {
        Intent intent = new Intent(this, ListaBorrarProductos.class);
        intent.putExtra("coleccion", coleccion);
        intent.putExtra("modo", modo);
        startActivity(intent);
    }
}