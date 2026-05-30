package com.example.proyecto_tfc;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyecto_tfc.detallesProductos.Detalle_Calzado;
import com.example.proyecto_tfc.detallesProductos.Detalle_Perfume;
import com.example.proyecto_tfc.detallesProductos.Detalle_Productos;
import com.example.proyecto_tfc.menu_Abajo.Fragmento_Perfil;
import com.example.proyecto_tfc.menu_Abajo.Fragmento_Probador;
import com.example.proyecto_tfc.menu_Arriba.recicleCarrito.PantallaCarritoCompra;
import com.example.proyecto_tfc.recicle.AdaptadorProductos;
import com.example.proyecto_tfc.recicle.Producto;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla principal de la aplicación.
 *
 * Esta clase se encarga de:
 * - Mostrar los productos obtenidos desde Firebase Firestore.
 * - Filtrar productos por categorías.
 * - Buscar productos mediante SearchView.
 * - Gestionar la navegación hacia los detalles de cada producto.
 * - Controlar el menú superior del carrito.
 * - Gestionar la navegación inferior mediante fragments.
 *
 * Los productos se muestran en un RecyclerView utilizando
 * un adaptador personalizado.
 */

public class PantallaPrincipal extends AppCompatActivity implements AdaptadorProductos.OnItemClickListener {

    private RecyclerView recyclerView;
    private AdaptadorProductos adapter;
    private List<Producto> lista = new ArrayList<>();
    private List<Button> botones = new ArrayList<>();
    private FirebaseFirestore db;
    private MaterialToolbar menuArriba;
    private BottomNavigationView menuAbajo;
    private SearchView buscador;
    private Button btnTodo, btnRopa, btnCalzado, btnPerfume;

    /**
     * Método principal de creación de la Activity.
     * Inicializa el RecyclerView, los menús superior e inferior,
     * los botones de categoría y el buscador.
     *
     * @param savedInstanceState Estado guardado de la instancia anterior, si existe.
     */
    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pantalla_principal);

        // INICIO DE FIREBASE
        db = FirebaseFirestore.getInstance();

        // RECYCLER
        recyclerView = findViewById(R.id.recyclerProductos);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new AdaptadorProductos(lista, this);
        recyclerView.setAdapter(adapter);

        // MENÚ ARRIBA
        menuArriba = findViewById(R.id.menuArriba);
        setSupportActionBar(menuArriba);
        menuArriba.setOnMenuItemClickListener(item -> {
            Intent intent = new Intent(PantallaPrincipal.this, PantallaCarritoCompra.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            return true;
        });

        // MENÚ ABAJO
        BottomNavigationView menuAbajo = findViewById(R.id.menuAbajo);
        LinearLayout contenedorPrincipal = findViewById(R.id.contenedorPrincipal);
        FrameLayout fragmentContainer = findViewById(R.id.fragment_container);
        menuAbajo.setOnItemSelectedListener(item -> {

            Fragment fragment = null;

            if (item.getItemId() == R.id.menu_casa) {

                fragmentContainer.setVisibility(View.GONE);
                contenedorPrincipal.setVisibility(View.VISIBLE);
                menuArriba.setVisibility(View.VISIBLE);

                return true;
            }

            else if (item.getItemId() == R.id.menu_probador) {

                contenedorPrincipal.setVisibility(View.GONE);
                fragmentContainer.setVisibility(View.VISIBLE);
                menuArriba.setVisibility(View.GONE);

                fragment = new Fragmento_Probador();
            }

            else if (item.getItemId() == R.id.menu_perfil) {

                contenedorPrincipal.setVisibility(View.GONE);
                fragmentContainer.setVisibility(View.VISIBLE);
                menuArriba.setVisibility(View.GONE);

                fragment = new Fragmento_Perfil();
            }

            if (fragment != null) {
                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, fragment)
                        .commit();
            }

            return true;
        });



        // El SearchView es una barra de búsqueda que va filtrando
        // los productos en tiempo real mientras el usuario escribe
        buscador = findViewById(R.id.buscador);
        buscador.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }
            @Override
            public boolean onQueryTextChange(String newText) {
                // llamada a la funcion filtrar del adpatador
                adapter.filtrar(newText);
                return true;
            }
        });



        // BOTONES DE CATEGORÍA
        inicializarBotones();
    }

    /**
     * Carga los productos de una única colección de Firestore y reemplaza la lista actual.
     * Usado cuando el usuario selecciona una categoría específica (Ropa, Calzado o Perfume).
     * Es decir, limpia lo que había antes y muestra solo los productos de esa categoría.
     * a diferencia de cargarTodo que ahi no borra la lista.
     * Por ejemplo: si estás en "Todo" y pulsas "Ropa", solo se cargan productos de Ropa.
     *
     * @param coleccion Nombre de la colección en Firestore ("Ropa", "Calzado" o "Perfume").
     */

    public void cargar(String coleccion) {
        lista.clear();
        db.collection(coleccion)
                .get()
                .addOnSuccessListener(query -> {
                    for (DocumentSnapshot doc : query) {
                        Producto p = doc.toObject(Producto.class);
                        if (p != null) {
                            p.setCollection(coleccion);
                            lista.add(p);
                        }
                    }
                    adapter.notifyDataSetChanged();
                    // Actualiza la lista original del adaptador
                    // para que el buscador funcione correctamenter
                    adapter.actualizarOriginal(lista);
                });
        }

    /**
     * Carga todos los productos disponibles de Firestore.
     * Se utiliza cuando el usuario selecciona la categoría "Todo",
     * combinando productos de Ropa, Calzado y Perfume.
     */
    public void cargarTodo() {
        lista.clear();
        cargarColeccion("Ropa");
        cargarColeccion("Calzado");
        cargarColeccion("Perfume");
    }

    /**
     * Carga los productos de una colección de Firestore y los añade a la lista existente.
     * A diferencia de {@link #cargar(String)}, no limpia la lista antes de cargar,
     * por lo que se usa para acumular productos de varias colecciones a la vez.
     *
     * @param coleccion Nombre de la colección en Firestore ("Ropa", "Calzado" o "Perfume").
     */
    public void cargarColeccion(String coleccion) {
        db.collection(coleccion)
                .get()
                .addOnSuccessListener(query -> {
                    for (DocumentSnapshot doc : query) {
                        Producto p = doc.toObject(Producto.class);
                        if (p != null) {
                            p.setCollection(coleccion);
                            lista.add(p);
                        }
                    }
                    adapter.notifyDataSetChanged();
                    // Actualiza la lista original del adaptador
                    // para que el buscador funcione correctamenter
                    adapter.actualizarOriginal(lista);
                });
        }

    /**
     * Inicializa los botones de filtro por categoría y asigna sus listeners.
     * Al pulsar cada botón se resalta visualmente y se carga la categoría correspondiente.
     */
    public void inicializarBotones() {
        btnTodo = findViewById(R.id.btnTodo);
        btnRopa = findViewById(R.id.btnRopa);
        btnCalzado = findViewById(R.id.btnCalzado);
        btnPerfume = findViewById(R.id.btnPerfume);

        botones.add(btnTodo);
        botones.add(btnRopa);
        botones.add(btnCalzado);
        botones.add(btnPerfume);

        // El buscador.setQuery sirve para borrar el texto del buscador cuando cambie de categoria
        btnTodo.setOnClickListener(v -> {
            seleccionar(btnTodo);
            buscador.setQuery("", false);
            cargarTodo();
        });
        btnRopa.setOnClickListener(v -> {
            seleccionar(btnRopa);
            buscador.setQuery("", false);
            cargar("Ropa");
        });
        btnCalzado.setOnClickListener(v -> {
            seleccionar(btnCalzado);
            buscador.setQuery("", false);
            cargar("Calzado");
        });
        btnPerfume.setOnClickListener(v -> {
            seleccionar(btnPerfume);
            buscador.setQuery("", false);
            cargar("Perfume");
        });

        btnTodo.performClick();
    }

    /**
     * Cambia el estilo visual del botón seleccionado y restaura el resto a su estado normal.
     * El botón activo se muestra con fondo naranja y texto dorado.
     *
     * @param seleccionado Botón que ha sido pulsado y debe mostrarse como activo.
     */
    public void seleccionar(Button seleccionado) {
        for (Button b : botones) {
            b.setBackgroundResource(R.drawable.fondo_botones_categorias);
            b.setTextColor(Color.parseColor("#2d1a00"));
        }
        seleccionado.setBackgroundResource(R.drawable.boton_btn_seleccionado);
        seleccionado.setTextColor(Color.parseColor("#FDBC11"));
    }

    /**
     * Funcion que se ejecuta cuando el usuario pulsa un producto del RecyclerView.
     * Abre la pantalla de detalle correspondiente según la colección del producto:
     * - Perfume- Detalle_Perfume (sin tallas ni probador)
     * - Calzado- Detalle_Calzado
     * - Ropa- Detalle_Productos
     *
     * @param producto Producto pulsado por el usuario.
     */
    @Override
    public void onItemClick(Producto producto) {
        // borra el texto del buscador al entrar en un producto
        buscador.setQuery("", false);

        Intent intent;
        String coleccion = producto.getCollection();

        if (coleccion != null && coleccion.equalsIgnoreCase("Perfume")) {
            intent = new Intent(this, Detalle_Perfume.class);
        } else if (coleccion != null && coleccion.equalsIgnoreCase("Calzado")) {
            intent = new Intent(this, Detalle_Calzado.class);
        } else {
            intent = new Intent(this, Detalle_Productos.class);
        }

        intent.putExtra("nombre", producto.getNombre());
        intent.putExtra("categoria", producto.getCategoria());
        intent.putExtra("precio", producto.getPrecio());
        intent.putExtra("imagen", producto.getImagen());
        startActivity(intent);
    }

    /**
     * Infla el menú superior desde el archivo XML de recursos.
     *
     * @param menu Menú a inflar.
     * @return true para que el menú se muestre correctamente.
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_arriba, menu);
        return true;
    }

    /**
     * No utilizado. Se mantiene por compatibilidad con versiones anteriores.
     */
    @Override
    public boolean onCreateOptionsMenu(MenuItem menu) {
        return false;
    }
}