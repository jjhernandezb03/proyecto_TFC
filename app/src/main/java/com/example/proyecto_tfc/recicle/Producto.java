package com.example.proyecto_tfc.recicle;

import java.util.Date;

public class Producto {

    private String nombre;
    private String categoria;
    private double precio;
    private String imagen;
    private String collection;
    private String talla;
    private String id;
    private Date fechaCompra;

    public Producto() {
    }

    public Producto(String nombre, String categoria, double precio, String imagen, String collection, String talla , String id) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.imagen = imagen;
        this.collection = collection;
        this.talla = talla;
        this.id=id;
    }

    public Date getFechaCompra() {
        return fechaCompra;
    }

    public void setFechaCompra(Date fechaCompra) {
        this.fechaCompra = fechaCompra;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() { return nombre; }
    public String getCategoria() { return categoria; }
    public double getPrecio() { return precio; }
    public String getImagen() {return imagen != null ? imagen.trim() : "";}

    public String getTalla() {
        return talla;
    }

    public String getCollection() { return collection; }



    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    public void setCollection(String collection) {
        this.collection = collection;
    }
}