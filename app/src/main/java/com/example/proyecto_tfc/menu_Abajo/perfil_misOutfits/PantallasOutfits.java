/**
 * PantallasOutfits.java
 * Activity que muestra los outfits guardados por el usuario.
 * Carga los outfits desde la subcolección "outfits" de Firestore en tiempo real,
 * los muestra en un RecyclerView con su nombre, fecha, miniaturas de productos
 * y precio total.
 * Permite eliminar outfits con un diálogo de confirmación
 * y añadir todos los productos de un outfit al carrito.
 *
 * @author Jose Joaquín
 * @version 1.0
 */

package com.example.proyecto_tfc.menu_Abajo.perfil_misOutfits;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyecto_tfc.R;
import com.example.proyecto_tfc.menu_Abajo.perfil_misOutfits.AdaptadorOutfits;
import com.example.proyecto_tfc.menu_Abajo.perfil_misOutfits.Outfit;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * PantallasOutfits.java
 *
 * Activity encargada de mostrar los outfits guardados por el usuario.
 *
 * Esta clase se encarga de:
 * - Obtener los outfits almacenados en la subcolección "outfits" de Firestore.
 * - Mostrar los outfits en un RecyclerView mediante un adaptador personalizado.
 * - Actualizar la información en tiempo real utilizando SnapshotListener.
 * - Ordenar los outfits por fecha de creación, mostrando primero los más recientes.
 * - Permitir la eliminación de outfits mediante su identificador en Firestore.
 * - Añadir al carrito todos los productos que forman parte de un outfit seleccionado.
 * - Gestionar la navegación de regreso a la pantalla anterior.
 *
 * Cada outfit contiene información como su nombre, fecha de creación y la
 * colección de productos asociados. Los datos se sincronizan automáticamente
 * con Firestore para mantener la interfaz actualizada.
 */

public class PantallasOutfits extends AppCompatActivity {

    private RecyclerView recyclerOutfits;
    private AdaptadorOutfits adaptador;
    private List<Outfit> listaOutfits = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pantallas_outfits);

        // Botón volver a la pantalla anterior
        ImageView btnVolver = findViewById(R.id.btnVolver);
        btnVolver.setOnClickListener(v -> finish());

        // Configura el RecyclerView principal con su adaptador
        recyclerOutfits = findViewById(R.id.recyclerOutfits);
        recyclerOutfits.setLayoutManager(new LinearLayoutManager(this));

        // Crea el adaptador con los listeners de eliminar y añadir al carrito
        adaptador = new AdaptadorOutfits(listaOutfits, new AdaptadorOutfits.OnOutfitClickListener() {

            // Recibe el outfit para saber cuál borrar en Firestore
            @Override
            public void onEliminarClick(Outfit outfit) {
                eliminarOutfit(outfit);
            }

            // Recibe el outfit para saber qué productos añadir al carrito
            @Override
            public void onAñadirCarritoClick(Outfit outfit) {
                añadirOutfitAlCarrito(outfit);
            }
        });

        recyclerOutfits.setAdapter(adaptador);

        // Carga los outfits desde Firestore
        cargarOutfits();
    }

    /**
     * Carga en tiempo real los outfits del usuario seleccionado desde Firestore
     * ordenados por fecha descendente (el más reciente primero).
     */
    public void cargarOutfits() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        FirebaseFirestore.getInstance()
                .collection("Usuarios")
                .document(uid)
                .collection("outfits")
                // Esta linea ordena por fechaCompra de más reciente a más antiguo
                .orderBy("fecha", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {

                    // Si hay error o no hay datos no hace nada
                    if (error != null || value == null) return;
                    // Limpia la lista antes de volver a rellenarla
                    listaOutfits.clear();
                    for (DocumentSnapshot doc : value.getDocuments()) {
                        // Convierte el Timestamp que te da Firebase a Date
                        com.google.firebase.Timestamp timestamp = doc.getTimestamp("fecha");
                        Date fecha = (timestamp != null) ? timestamp.toDate() : null;
                        // Obtiene la lista de productos del outfit
                        List<Map<String, Object>> productos =
                                (List<Map<String, Object>>) doc.get("productos");

                        // Construye el objeto Outfit con los datos de Firestore
                        Outfit outfit = new Outfit(
                                doc.getId(),
                                doc.getString("nombre"),
                                fecha,
                                productos
                        );
                        // añade los outfit a la lista
                        listaOutfits.add(outfit);
                    }
                    adaptador.notifyDataSetChanged();
                });
    }

    /**
     * Elimina el outfit de Firestore y lo quita visualmente de la lista.
     * Es llamada desde el listener onEliminarClick del adaptador.
     *
     * @param outfit   Outfit a eliminar.
     */
    public void eliminarOutfit(Outfit outfit) {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        FirebaseFirestore.getInstance()
                .collection("Usuarios")
                .document(uid)
                .collection("outfits")
                // Usamos outfit.getId() para saber exactamente qué documento borrar en Firestore
                .document(outfit.getId())
                .delete()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Outfit eliminado", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error al eliminar", Toast.LENGTH_SHORT).show()
                );
    }
    /**
     * Añade todos los productos del outfit a la subcolección
     * "carrito" del usuario en Firestore.
     * Es llamada desde el listener onAnadirCarritoClick del adaptador.
     *
     * @param outfit Outfit cuyos productos se añadirán al carrito.
     */
    public void añadirOutfitAlCarrito(Outfit outfit) {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Recorre cada producto del outfit y lo añade al carrito
        if (outfit.getProductos() != null) {
            for (Map<String, Object> producto : outfit.getProductos()) {
                db.collection("Usuarios")
                        .document(uid)
                        .collection("compras")
                        .add(producto)
                        .addOnFailureListener(e ->
                                Toast.makeText(this, "Error al añadir al carrito", Toast.LENGTH_SHORT).show()
                        );
            }
            Toast.makeText(this, "Outfit añadido al carrito", Toast.LENGTH_SHORT).show();
        }
    }
}