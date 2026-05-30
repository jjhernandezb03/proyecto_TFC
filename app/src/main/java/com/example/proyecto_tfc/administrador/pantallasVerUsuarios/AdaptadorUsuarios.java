package com.example.proyecto_tfc.administrador.pantallasVerUsuarios;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyecto_tfc.R;

import java.util.List;

/**
 * Adaptador para mostrar la lista de usuarios clientes en el panel admin.
 * Cada item muestra el nombre y el correo del usuario.
 */
public class AdaptadorUsuarios extends RecyclerView.Adapter<AdaptadorUsuarios.UsuarioViewHolder> {

    private List<String> listaNombres;
    private List<String> listaCorreos;

    /**
     * Constructor del adaptador.
     *
     * @param listaNombres Lista de nombres de los usuarios.
     * @param listaCorreos Lista de correos de los usuarios.
     */
    public AdaptadorUsuarios(List<String> listaNombres, List<String> listaCorreos) {
        this.listaNombres = listaNombres;
        this.listaCorreos = listaCorreos;
    }

    @NonNull
    @Override
    public UsuarioViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ver_usuario, parent, false);
        return new UsuarioViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull UsuarioViewHolder holder, int position) {
        holder.txtNombre.setText(listaNombres.get(position));
        holder.txtCorreo.setText(listaCorreos.get(position));
    }

    @Override
    public int getItemCount() {
        return listaNombres.size();
    }

    /**
     * ViewHolder que representa cada item de usuario en el RecyclerView.
     */
    public class UsuarioViewHolder extends RecyclerView.ViewHolder {

        TextView txtNombre, txtCorreo;

        public UsuarioViewHolder(@NonNull View itemView) {
            super(itemView);
            txtNombre = itemView.findViewById(R.id.txtNombreUsuario);
            txtCorreo = itemView.findViewById(R.id.txtCorreoUsuario);
        }
    }
}