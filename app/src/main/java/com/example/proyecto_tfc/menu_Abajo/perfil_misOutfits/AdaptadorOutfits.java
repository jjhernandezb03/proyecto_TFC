/**
 * AdaptadorOutfits.java
 *
 * Adaptador personalizado para un RecyclerView que muestra una lista de outfits
 * guardados por el usuario.
 *
 * Cada tarjeta muestra el nombre del outfit, la fecha, el precio total,
 * las miniaturas de los productos y los botones de eliminar y añadir al carrito.
 *
 * Utiliza un RecyclerView anidado para mostrar las miniaturas de los productos
 * usando el mismo AdaptadorProductos que ya existe en el proyecto.
 *
 * @author Jose Joaquín
 * @version 1.0
 */

package com.example.proyecto_tfc.menu_Abajo.perfil_misOutfits;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyecto_tfc.R;
import com.example.proyecto_tfc.recicle.AdaptadorProductos;
import com.example.proyecto_tfc.recicle.Producto;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * AdaptadorOutfits.java
 *
 * Adaptador personalizado para un RecyclerView encargado de mostrar una lista
 * de outfits guardados por el usuario.
 *
 * Cada elemento del RecyclerView representa un outfit e incluye su nombre,
 * fecha de creación, número de prendas, precio total y miniaturas de los productos
 * que lo componen.
 *
 * Esta clase utiliza un RecyclerView anidado para mostrar las miniaturas de los
 * productos de cada outfit, reutilizando el AdaptadorProductos en modo de solo imagen.
 *
 * Además, gestiona las acciones del usuario mediante:
 * - Eliminación de outfits con confirmación mediante diálogo.
 * - Añadir todos los productos del outfit directamente al carrito.
 *
 */
public class AdaptadorOutfits extends RecyclerView.Adapter<AdaptadorOutfits.OutfitViewHolder> {

    private List<Outfit> listaOutfits;
    private OnOutfitClickListener listener;

    /**
     * Interfaz para manejar los clics de eliminar y añadir al carrito.
     */
    public interface OnOutfitClickListener {
        void onEliminarClick(Outfit outfit);
        void onAñadirCarritoClick(Outfit outfit);
    }

    /**
     * Constructor del adaptador.
     *
     * @param listaOutfits Lista de outfits a mostrar.
     * @param listener     Escucha para manejar los clics.
     */
    public AdaptadorOutfits(List<Outfit> listaOutfits, OnOutfitClickListener listener) {
        this.listaOutfits = listaOutfits;
        this.listener = listener;
    }

    @NonNull
    @Override
    public OutfitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_historial_outfits, parent, false);
        return new OutfitViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull OutfitViewHolder holder, int position) {

        Outfit outfit = listaOutfits.get(position);

        // Nombre del outfit
        holder.txtNombre.setText(outfit.getNombre());

        // Fecha puesta en español
        if (outfit.getFecha() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", new Locale("es", "ES"));
            holder.txtFecha.setText(sdf.format(outfit.getFecha()));
        }

        // Calcula el precio total sumando el precio de cada producto del outfit
        double total = 0;
        if (outfit.getProductos() != null) {
            for (Map<String, Object> p : outfit.getProductos()) {
                Object precio = p.get("precio");
                if (precio instanceof Number) {
                    total += ((Number) precio).doubleValue();
                }
            }
        }
        // Muestra el número de prendas y el precio total
        holder.txtPrendas.setText(outfit.getProductos() != null ?
                outfit.getProductos().size() + " prendas · " + String.format("%.2f", total) + "€" : "");


        // Convierte los Mapas de productos a objetos Producto para usar el AdaptadorProductos
        List<Producto> listaProductos = new ArrayList<>();
        if (outfit.getProductos() != null) {
            for (Map<String, Object> map : outfit.getProductos()) {
                Object precio = map.get("precio");
                double precioFinal = (precio instanceof Number) ? ((Number) precio).doubleValue() : 0.0;

                Producto p = new Producto(
                        map.get("nombre")    != null ? map.get("nombre").toString()    : "",
                        map.get("categoria") != null ? map.get("categoria").toString() : "",
                        precioFinal, map.get("imagen")    != null ? map.get("imagen").toString() : "",
                        null, null, null);
                listaProductos.add(p);
            }
        }

        // Asigna el AdaptadorProductos en modoProbador=true para  que solo muestre solo las imagenes -  (las miniaturas)
        holder.recyclerMiniaturas.setLayoutManager(
                new LinearLayoutManager(holder.itemView.getContext(), LinearLayoutManager.HORIZONTAL, false));
        holder.recyclerMiniaturas.setAdapter(new AdaptadorProductos(listaProductos, null, true));

        // Botón para eliminar con un dialogo de confirmación
        holder.btnEliminar.setOnClickListener(v -> {
            new AlertDialog.Builder(holder.itemView.getContext())
                    .setTitle("Eliminar outfit")
                    .setMessage("¿Seguro que quieres eliminar \"" + outfit.getNombre() + "\"?")
                    .setPositiveButton("Eliminar", (dialog, which) -> {
                        if (listener != null) {
                            listener.onEliminarClick(outfit);
                        }
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });

        // Botón para añadir al carrito todos los productos del outfit
        holder.btnCarrito.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAñadirCarritoClick(outfit);
            }
        });
    }

    /**
     * Devuelve el número total de outfits en la lista.
     * @return cantidad de outfits que se mostrarán en el RecyclerView.
     */
    @Override
    public int getItemCount() {
        return listaOutfits.size();
    }

    /**
     * ViewHolder que representa cada tarjeta de outfit en el RecyclerView.
     */
    public class OutfitViewHolder extends RecyclerView.ViewHolder {

        TextView txtNombre, txtFecha, txtPrendas;
        RecyclerView recyclerMiniaturas;
        LinearLayout btnEliminar, btnCarrito;

        public OutfitViewHolder(@NonNull View itemView) {
            super(itemView);

            txtNombre          = itemView.findViewById(R.id.txtNombreOutfit);
            txtFecha           = itemView.findViewById(R.id.txtFechaOutfit);
            txtPrendas         = itemView.findViewById(R.id.txtPrendasOutfit);
            recyclerMiniaturas = itemView.findViewById(R.id.recyclerProductosOutfit);
            btnEliminar        = itemView.findViewById(R.id.btnEliminarOutfit);
            btnCarrito         = itemView.findViewById(R.id.btnAnadirCarrito);
        }
    }
}