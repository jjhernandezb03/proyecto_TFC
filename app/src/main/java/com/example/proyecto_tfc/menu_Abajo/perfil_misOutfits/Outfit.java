package com.example.proyecto_tfc.menu_Abajo.perfil_misOutfits;

import java.util.Date;
import java.util.List;
import java.util.Map;

public class Outfit {

    private String id;
    private String nombre;
    private Date fecha;
    private List<Map<String, Object>> productos;

    public Outfit() {}

    public Outfit(String id, String nombre, Date fecha, List<Map<String, Object>> productos) {
        this.id = id;
        this.nombre = nombre;
        this.fecha = fecha;
        this.productos = productos;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public Date getFecha() { return fecha; }
    public List<Map<String, Object>> getProductos() { return productos; }

    public void setId(String id) { this.id = id; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setFecha(Date fecha) { this.fecha = fecha; }
    public void setProductos(List<Map<String, Object>> productos) { this.productos = productos; }
}

