package com.example.proyecto_tfc.recicle;

import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.proyecto_tfc.R;

import java.util.ArrayList;
import java.util.List;


/**
 * AdapatodorProducto.java
 *
 * Clase adaptadora para la gestión y visualización de productos dentro de un RecyclerView.
 *
 *
 * Su función principal es enlazar los datos de los objetos {@link Producto}
 * con la interfaz gráfica definida en cada elemento de la lista, permitiendo
 * además la interacción mediante eventos de selección y la realización de
 * búsquedas dinámicas por nombre.
 *
 * La clase soporta dos modos de funcionamiento:
 * - Modo estándar: muestra la imagen y el nombre del producto.
 * - Modo probador: muestra únicamente la imagen del producto.
 *
 * También mantiene una copia de la colección original de productos para
 * restaurar los datos tras aplicar filtros de búsqueda.
 */
public class AdaptadorProductos extends RecyclerView.Adapter<AdaptadorProductos.EventoViewHolder> {

    private List<Producto> listaProductos;
    private List<Producto> listaOriginal ; // ← lista completa sin filtrar
    private OnItemClickListener listener;
    private boolean modoProbador = false;

    /**
     * Interfaz para manejar clics en los elementos del RecyclerView.
     */
    public interface OnItemClickListener {
        boolean onCreateOptionsMenu(MenuItem menu);
        void onItemClick(Producto producto);
    }

    /**
     * Constructor para Pantalla PRINCIPAL.
     */
    public AdaptadorProductos(List<Producto> listaProductos, OnItemClickListener listener) {
        this.listaProductos = listaProductos;
        this.listaOriginal = new ArrayList<>(listaProductos);
        this.listener = listener;
    }

    /**
     * Constructor para PROBADOR.
     */
    public AdaptadorProductos(List<Producto> listaProductos, OnItemClickListener listener, boolean modoProbador) {
        this.listaProductos = listaProductos;
        this.listaOriginal = new ArrayList<>(listaProductos);
        this.listener = listener;
        this.modoProbador = modoProbador;
    }

    @NonNull
    @Override
    public EventoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_productos, parent, false);
        return new EventoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull EventoViewHolder holder, int position) {
        Producto producto = listaProductos.get(position);

        Glide.with(holder.itemView.getContext())
                .load(producto.getImagen() != null ? producto.getImagen().trim() : null)
                .into(holder.imgEvento);

        if (modoProbador) {
            holder.txtNombre.setVisibility(View.GONE);
        } else {
            holder.txtNombre.setVisibility(View.VISIBLE);
            holder.txtNombre.setText(producto.getNombre());
        }
    }

    @Override
    public int getItemCount() {
        return listaProductos.size();
    }

    /**
     * Actualiza la lista original cuando se cambia de categoría.
     * Se llama cada vez que se carga una nueva categoría desde Firestore.
     *
     * @param nuevaLista Nueva lista cargada desde Firestore.
     */
    public void actualizarOriginal(List<Producto> nuevaLista) {
        listaOriginal = new ArrayList<>(nuevaLista);
    }

    /**
     * Filtra la lista de productos por nombre en tiempo real.
     * Si el texto está vacío restaura la lista completa.
     *
     * @param texto Texto introducido por el usuario en el buscador.
     */
    public void filtrar(String texto) {
        listaProductos.clear();
        if (texto.isEmpty()) {
            listaProductos.addAll(listaOriginal);
        } else {
            String busqueda = texto.toLowerCase().trim();
            for (Producto p : listaOriginal) {
                if (p.getNombre() != null && p.getNombre().toLowerCase().contains(busqueda)) {
                    listaProductos.add(p);
                }
            }
        }
        notifyDataSetChanged();
    }


    /**
     * ViewHolder que representa cada ítem de producto en el RecyclerView.
     */
    public class EventoViewHolder extends RecyclerView.ViewHolder {

        ImageView imgEvento;
        TextView txtNombre;

        public EventoViewHolder(@NonNull View itemView) {
            super(itemView);

            imgEvento = itemView.findViewById(R.id.imagenProducto);
            txtNombre = itemView.findViewById(R.id.nombre_Producto);

            itemView.setOnClickListener(v -> {
                int posicion = getBindingAdapterPosition();
                if (listener != null && posicion != RecyclerView.NO_POSITION) {
                    Producto productos = listaProductos.get(posicion);
                    listener.onItemClick(productos);
                }
            });
        }
    }
}