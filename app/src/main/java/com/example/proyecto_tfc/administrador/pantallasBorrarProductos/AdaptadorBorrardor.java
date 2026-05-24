package com.example.proyecto_tfc.administrador.pantallasBorrarProductos;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.proyecto_tfc.R;
import com.example.proyecto_tfc.recicle.Producto;

import java.util.ArrayList;
import java.util.List;

/**
 * Adaptador para mostrar la lista de productos en la pantalla de borrar o modificar.
 * Cada item muestra imagen, nombre, categoría y precio.
 * - modo "borrar"    → muestra el botón papelera para eliminar el producto
 * - modo "modificar" → oculta el botón papelera y al pulsar el item abre la edición
 */
public class AdaptadorBorrardor extends RecyclerView.Adapter<AdaptadorBorrardor.ViewHolder> {

    private List<Producto> listaProductos;
    private List<Producto> listaOriginal = new ArrayList<>();
    private OnBorrarClickListener listener;

    // Modo del adaptador: "borrar" o "modificar"
    private String modo;

    public interface OnBorrarClickListener {
        void onBorrarClick(Producto producto);
    }

    /**
     * Constructor para modo borrar.
     */
    public AdaptadorBorrardor(List<Producto> lista, OnBorrarClickListener listener) {
        this.listaProductos = lista;
        this.listaOriginal = new ArrayList<>(lista);
        this.listener = listener;
        this.modo = "borrar";
    }

    /**
     * Constructor para modo borrar o modificar.
     *
     * @param modo "borrar" o "modificar"
     */
    public AdaptadorBorrardor(List<Producto> lista, OnBorrarClickListener listener, String modo) {
        this.listaProductos = lista;
        this.listaOriginal = new ArrayList<>(lista);
        this.listener = listener;
        this.modo = modo;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_productos_carrito, parent, false);
        return new ViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Producto p = listaProductos.get(position);

        holder.txtNombre.setText(p.getNombre());
        holder.txtCategoria.setText(p.getCategoria());
        holder.txtPrecio.setText(String.format("%.2f€", p.getPrecio()));
        // En el admin no mostramos talla
        holder.txtTalla.setVisibility(View.GONE);

        Glide.with(holder.itemView.getContext())
                .load(p.getImagen())
                .into(holder.imgProducto);

        if ("modificar".equals(modo)) {
            // En modo modificar oculta la papelera y al pulsar el item abre la edición
            holder.btnEliminar.setVisibility(View.GONE);
            holder.itemView.setOnClickListener(v -> listener.onBorrarClick(p));
        } else {
            // En modo borrar muestra la papelera y al pulsarla confirma el borrado
            holder.btnEliminar.setVisibility(View.VISIBLE);
            holder.btnEliminar.setOnClickListener(v -> listener.onBorrarClick(p));
        }
    }

    @Override
    public int getItemCount() {
        return listaProductos.size();
    }

    /**
     * Actualiza la lista original cuando se cargan nuevos productos.
     *
     * @param nuevaLista Nueva lista cargada desde Firestore.
     */
    public void actualizarOriginal(List<Producto> nuevaLista) {
        listaOriginal = new ArrayList<>(nuevaLista);
    }

    /**
     * Filtra la lista por nombre en tiempo real.
     * Si el texto está vacío restaura la lista completa.
     *
     * @param texto Texto introducido en el buscador.
     */
    public void filtrar(String texto) {
        listaProductos.clear();
        if (texto.isEmpty()) {
            listaProductos.addAll(listaOriginal);
        } else {
            String busqueda = texto.toLowerCase().trim();
            for (Producto p : listaOriginal) {
                // Busca el producto por el nombre
                if (p.getNombre() != null && p.getNombre().toLowerCase().contains(busqueda)) {
                    listaProductos.add(p);
                }
            }
        }
        notifyDataSetChanged();
    }

    /**
     * ViewHolder que representa cada item de producto en el RecyclerView.
     */
    public class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProducto;
        TextView txtNombre, txtCategoria, txtPrecio, txtTalla;
        LinearLayout btnEliminar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProducto = itemView.findViewById(R.id.imgProductoCesta);
            txtNombre = itemView.findViewById(R.id.txtNombreCesta);
            txtCategoria = itemView.findViewById(R.id.txtCategoriaCesta);
            txtPrecio = itemView.findViewById(R.id.txtPrecioCesta);
            txtTalla = itemView.findViewById(R.id.txtTallaCesta);
            btnEliminar = itemView.findViewById(R.id.btnEliminarCesta);
        }
    }
}