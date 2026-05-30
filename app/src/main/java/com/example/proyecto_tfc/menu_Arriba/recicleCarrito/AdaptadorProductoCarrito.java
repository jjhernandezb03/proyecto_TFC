/**
 * AdaptadorProductoCarrito.java
 *
 * Adaptador personalizado para un RecyclerView que muestra una lista de productos
 * en la cesta de compra y también en el historial de compras.
 *
 * Utiliza Glide para cargar imágenes desde URLs.
 * Implementa una interfaz de escucha para manejar los clics en los elementos de la lista.
 *
 * Cada ítem muestra el nombre, categoría, precio e imagen del producto.
 * En modo historial oculta el botón eliminar y muestra la fecha de compra arriba del item.
 *
 * @author Jose Joaquín
 * @version 1.0
 */

package com.example.proyecto_tfc.menu_Arriba.recicleCarrito;

import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.proyecto_tfc.R;
import com.example.proyecto_tfc.recicle.Producto;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * AdaptadorProductoCarrito.java
 *
 * Adaptador personalizado para un RecyclerView encargado de mostrar una lista
 * de productos en la cesta de compra y en el historial de compras de la aplicación.
 *
 * Esta clase se encarga de:
 * - Inflar el diseño de cada elemento de producto.
 * - Mostrar la información del producto (nombre, categoría, precio e imagen).
 * - Cargar las imágenes de los productos utilizando la librería Glide.
 * - Gestionar los eventos de selección y eliminación mediante un listener.
 * - Permitir un modo historial donde se oculta el botón de eliminar.
 * - Mostrar la fecha de compra cuando el adaptador se encuentra en modo historial.
 *
 * Utiliza el patrón ViewHolder para optimizar el rendimiento del RecyclerView
 * y mejorar la experiencia de navegación del usuario.
 *
 */


public class AdaptadorProductoCarrito extends RecyclerView.Adapter<AdaptadorProductoCarrito.CestaViewHolder> {

    private List<Producto> listaProductos;
    private OnItemClickListener listener;

    // Modo historial- oculta el botón eliminar y muestra la fecha de compra arriba del item
    // Funciona igual que el modoProbador del AdaptadorProductos
    private boolean modoHistorial = false;

    /**
     * Interfaz para manejar clics en los elementos del RecyclerView.
     */
    public interface OnItemClickListener {
        boolean onCreateOptionsMenu(MenuItem menu);
        void onItemClick(Producto producto);
        void onEliminarClick(Producto producto);
    }

    /**
     * Constructor para el carrito de compras normal.
     *
     * @param listaProductos Lista de objetos Producto a mostrar.
     * @param listener Escucha para manejar clics en ítems.
     */
    public AdaptadorProductoCarrito(List<Producto> listaProductos, OnItemClickListener listener) {
        this.listaProductos = listaProductos;
        this.listener = listener;
    }

    /**
     * Constructor para el historial de compras.
     * Cuando modoHistorial es true oculta el botón eliminar
     * y muestra la fecha de compra arriba de cada item.
     *
     * @param listaProductos Lista de objetos Producto a mostrar.
     * @param listener Escucha para manejar clics en ítems.
     * @param modoHistorial true para activar el modo historial.
     */
    public AdaptadorProductoCarrito(List<Producto> listaProductos, OnItemClickListener listener, boolean modoHistorial) {
        this.listaProductos = listaProductos;
        this.listener = listener;
        this.modoHistorial = modoHistorial;
    }

    @NonNull
    @Override
    public CestaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_productos_carrito, parent, false);
        return new CestaViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull CestaViewHolder holder, int position) {

        Producto producto = listaProductos.get(position);

        // Muestra los datos del producto
        holder.txtNombre.setText(producto.getNombre());
        holder.txtCategoria.setText(producto.getCategoria());
        holder.txtPrecio.setText(String.format("%.2f€", producto.getPrecio()));

        // Carga la imagen del producto de forma segura con Glide
        Glide.with(holder.itemView.getContext())
                .load(producto.getImagen() != null ? producto.getImagen().trim() : null)
                .into(holder.imgProducto);

        if (modoHistorial) {
            // En modo historial oculta el botón de eliminar con el View.Gone
            holder.btnEliminar.setVisibility(View.GONE);

            // Muestra la fecha de compra arriba del item
            // getFechaCompra() devuelve un Date que guardamos en Firestore como Timestamp
            Date fechaCompra = producto.getFechaCompra();
            if (fechaCompra != null) {
                // Formatea la fecha para que se muestre en el formato español
                SimpleDateFormat formato = new SimpleDateFormat("dd MMM yyyy · HH:mm", new Locale("es", "ES"));
                holder.txtFechaCompra.setText(formato.format(fechaCompra));
                holder.txtFechaCompra.setVisibility(View.VISIBLE);
            }

        } else {
            // En modo carrito normal oculta la fecha con el View.Gone
            // y muestra el botón eliminar con el View.visible
            holder.txtFechaCompra.setVisibility(View.GONE);
            holder.btnEliminar.setVisibility(View.VISIBLE);
            holder.btnEliminar.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEliminarClick(producto);
                }
            });
        }
    }

    /**
     * Devuelve el número total de elementos en la lista de productos.
     * @return cantidad de productos que se mostrarán en el RecyclerView.
     */
    @Override
    public int getItemCount() {
        return listaProductos.size();
    }

    /**
     * ViewHolder que representa cada ítem de la cesta en el RecyclerView.
     */
    public class CestaViewHolder extends RecyclerView.ViewHolder {

        ImageView imgProducto;
        TextView txtNombre, txtCategoria, txtPrecio, txtFechaCompra;
        LinearLayout btnEliminar;

        public CestaViewHolder(@NonNull View itemView) {
            super(itemView);

            imgProducto = itemView.findViewById(R.id.imgProductoCesta);
            txtNombre = itemView.findViewById(R.id.txtNombreCesta);
            txtCategoria = itemView.findViewById(R.id.txtCategoriaCesta);
            txtPrecio = itemView.findViewById(R.id.txtPrecioCesta);
            // Campo donde se muestra la fecha de compra en modo historial
            txtFechaCompra = itemView.findViewById(R.id.txtFechaCompra);
            btnEliminar = itemView.findViewById(R.id.btnEliminarCesta);

            itemView.setOnClickListener(v -> {
                int posicion = getBindingAdapterPosition();
                if (listener != null && posicion != RecyclerView.NO_POSITION) {
                    Producto productoSeleccionado = listaProductos.get(posicion);
                    listener.onItemClick(productoSeleccionado);
                }
            });
        }
    }
}