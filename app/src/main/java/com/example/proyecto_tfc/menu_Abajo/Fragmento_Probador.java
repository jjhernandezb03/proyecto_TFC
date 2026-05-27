package com.example.proyecto_tfc.menu_Abajo;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyecto_tfc.R;
import com.example.proyecto_tfc.recicle.AdaptadorProductos;
import com.example.proyecto_tfc.recicle.Producto;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Fragmento del probador virtual.
 * Muestra tres RecyclerViews horizontales con los productos añadidos al probador:
 * uno para la parte de arriba (camisetas, abrigos...), uno para el medio (pantalones, faldas...)
 * y uno para el calzado (zapatos, zapatillas...).
 * Permite guardar el outfit visible en ese momento con un nombre personalizado.
 */
public class Fragmento_Probador extends Fragment {

    private RecyclerView arriba, medio, abajo;

    private List<Producto> listaArriba = new ArrayList<>();
    private List<Producto> listaMedio = new ArrayList<>();
    private List<Producto> listaAbajo = new ArrayList<>();

    private AdaptadorProductos adapterArriba;
    private AdaptadorProductos adapterMedio;
    private AdaptadorProductos adapterAbajo;

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_fragmento__probador, container, false);

        arriba = view.findViewById(R.id.idCamisetas);
        medio = view.findViewById(R.id.idPantalones);
        abajo = view.findViewById(R.id.idZapatos);

        // Scroll horizontal
        arriba.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        medio.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        abajo.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));

        // Botón guardar outfit
        Button btnGuardar = view.findViewById(R.id.btnGuardarOutfit);
        btnGuardar.setOnClickListener(v -> {

            Producto pArriba = getProductoVisible(arriba, listaArriba);
            Producto pMedio  = getProductoVisible(medio,  listaMedio);
            Producto pAbajo  = getProductoVisible(abajo,  listaAbajo);

            List<Producto> seleccionados = new ArrayList<>();
            if (pArriba != null) seleccionados.add(pArriba);
            if (pMedio  != null) seleccionados.add(pMedio);
            if (pAbajo  != null) seleccionados.add(pAbajo);

            if (seleccionados.isEmpty()) {
                Toast.makeText(getContext(), "No hay productos en el probador", Toast.LENGTH_SHORT).show();
                return;
            }

            mostrarDialogoNombre(seleccionados);
        });

        // Carga los productos favoritos (los productos que añada al probador) desde Firebase
        cargarOutfits();

        return view;
    }

    /**
     * Devuelve el producto que está visible en ese momento en el RecyclerView.
     * Primero intenta obtener el primer producto completamente visible en pantalla.
     * Si no hay ninguno completamente visible (al hacer scroll se queda un producto a medias),
     * coge el primer producto que se vea aunque sea un poco.
     *
     * @param recyclerView RecyclerView del que se quiere obtener el producto visible.
     * @param lista Lista de productos asociada a ese RecyclerView.
     * @return El producto visible o null si la lista está vacía.
     */
    public Producto getProductoVisible(RecyclerView recyclerView, List<Producto> lista) {
        if (lista == null || lista.isEmpty()) return null;
        // Coge el LayoutManager del RecyclerView y lo convierte a LinearLayoutManager
        // para poder usar sus métodos de posición
        LinearLayoutManager lineaLayout = (LinearLayoutManager) recyclerView.getLayoutManager();
        // Intenta obtener el primer item en la primera posicion (findFirstCompletelyVisibleItemPosition)
        // que este completamente visible en pantalla
        int posicion = lineaLayout.findFirstCompletelyVisibleItemPosition();
        // Si no hay ningún producto completamente visible
        // (al hacer scroll se queda un producto a medias),
        // pues se coge el primer producto que se vea, aunque sea un poco.
        // RecyclerView.NO_ID vale -1 y significa que no se encontró ninguna posición válida
        if (posicion == RecyclerView.NO_ID) {
            posicion = lineaLayout.findFirstVisibleItemPosition();
        }
        // Si la posición es válida, devuelve el producto correspondiente
        if (posicion >= 0 && posicion < lista.size()) {
            return lista.get(posicion);
        }
        return null;
    }

    /**
     * Muestra un diálogo para que el usuario escriba el nombre del outfit
     * cuando pulse el botón guardar outfit.
     * Si el nombre está vacío muestra un aviso y no guarda nada.
     *
     * @param productos Lista de productos visibles en el probador en ese momento.
     */
    public void mostrarDialogoNombre(List<Producto> productos) {
        EditText input = new EditText(getContext());
        input.setHint("Ej: Look verano");
        input.setPadding(50, 30, 50, 30);

        new AlertDialog.Builder(getContext())
                .setTitle("Guardar outfit")
                .setView(input)
                .setPositiveButton("Confirmar", (dialog, which) -> {
                    String nombre = input.getText().toString().trim();
                    if (!nombre.isEmpty()) {
                        guardarOutfit(nombre, productos);
                    } else {
                        Toast.makeText(getContext(), "Ponle un nombre al outfit", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    /**
     * Guarda el outfit en Firestore con el nombre, la fecha actual y la lista de productos visibles.
     * Cada producto se convierte en un mapa con sus campos para poder guardarlo en Firestore.
     * La fecha se obtiene automáticamente del servidor de Firebase con serverTimestamp().
     *
     * @param nombre Nombre del outfit introducido por el usuario.
     * @param productos Lista de productos que forman el outfit.
     */
    public void guardarOutfit(String nombre, List<Producto> productos) {

        // Obtiene el ID del usuario autenticado actualmente
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // Crea la lista de productos que se guardará en Firestore
        // Cada producto se convierte en un Mapa con sus campos
        List<Map<String, Object>> listaProducto = new ArrayList<>();
        for (Producto p : productos) {
            Map<String, Object> prod = new HashMap<>();
            prod.put("nombre",    p.getNombre());
            prod.put("categoria", p.getCategoria());
            prod.put("precio",    p.getPrecio());
            prod.put("imagen",    p.getImagen());
            listaProducto.add(prod);
        }

        // Crea el documento del outfit con su nombre, fecha y lista de productos
        Map<String, Object> outfit = new HashMap<>();
        outfit.put("nombre",    nombre);
        // En este campo coge la fecha actual de Firebase
        outfit.put("fecha", FieldValue.serverTimestamp());
        outfit.put("productos", listaProducto);

        // Guarda el outfit en la subcolección "outfits" del usuario
        // .add() genera un ID único automáticamente para cada outfit
        FirebaseFirestore.getInstance()
                .collection("Usuarios")
                .document(uid)
                .collection("outfits")
                .add(outfit)
                .addOnSuccessListener(ref ->
                        Toast.makeText(getContext(), "Outfit guardado", Toast.LENGTH_SHORT).show()
                )
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Error al guardar", Toast.LENGTH_SHORT).show()
                );
    }

    /**
     * Carga los productos que el usuario ha añadido al probador desde Firestore.
     * Los productos se clasifican automáticamente en tres filas según su categoría:
     * arriba (camisetas, abrigos...), medio (pantalones, faldas...) y abajo (zapatos, zapatillas...).
     * Usa addSnapshotListener para actualizarse en tiempo real si hay cambios en Firebase.
     */
    public void cargarOutfits() {

        // Esto sirve para saber el usuario actual autenticado en Firebase
        String idUsuario = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("Usuarios")
                .document(idUsuario)
                .collection("favoritos")
                .addSnapshotListener((value, error) -> {

                    if (error != null || value == null) return;
                    // Limpiar listas antes de actualizar datos desde Firebase
                    listaArriba.clear();
                    listaMedio.clear();
                    listaAbajo.clear();

                    for (DocumentSnapshot doc : value.getDocuments()) {

                        // Evita que se pare la aplicación si el precio es null
                        Double precio = doc.getDouble("precio");
                        double safePrecio = (precio != null) ? precio : 0.0;

                        // Construye el objeto Producto con los datos de Firestore
                        Producto p = new Producto(
                                doc.getString("nombre"),
                                doc.getString("categoria"),
                                safePrecio,
                                doc.getString("imagen"),
                                null, null, null
                        );


                        // Convierte la categoría a minúsculas para evitar problemas
                        String outfit = p.getCategoria().toLowerCase();
                        // Si el tipo de prodcto no coincide con ninguna
                        // el producto simplemente no aparece en el probador


                        // Si el tipo de producto contiene alguna de estas palabras,
                        // la imagen se va a la sección de ARRIBA (parte superior del cuerpo)
                        if (outfit.contains("camisa") ||
                                outfit.contains("camiseta") ||
                                outfit.contains("sudadera") ||
                                outfit.contains("abrigo")) {
                            listaArriba.add(p);
                        }
                        // Si el tipo de producto contiene alguna de estas palabras,
                        // la imagen se va la sección del MEDIO (parte inferior del cuerpo)
                        else if (outfit.contains("pantalon") ||
                                outfit.contains("falda") ||
                                outfit.contains("short") ||
                                outfit.contains("vestido")) {
                            listaMedio.add(p);
                        }
                        // Si el tipo de producto contiene alguna de estas palabras,
                        // la imagen se va a la sección de ABAJO (calzado)
                        else if (outfit.contains("zapatos") ||
                                outfit.contains("zapatillas") ||
                                outfit.contains("chanclas") ||
                                outfit.contains("zapatillas casa")) {
                            listaAbajo.add(p);
                        }





                    }

                    // Crea los adaptadores con las listas ya divididas por categoría
                    adapterArriba = new AdaptadorProductos(listaArriba, null, true);
                    adapterMedio = new AdaptadorProductos(listaMedio, null, true);
                    adapterAbajo = new AdaptadorProductos(listaAbajo, null, true);

                    // Asigna cada adaptador a su RecyclerView para que muestre sus productos
                    arriba.setAdapter(adapterArriba);
                    medio.setAdapter(adapterMedio);
                    abajo.setAdapter(adapterAbajo);
                });
    }
}