/**
 * Artículo del catálogo. Es a la vez la tabla "productos" de SQLite (Room)
 * y el objeto que llegará en JSON desde la API (Gson).
 * Autor: Aimar (Reto 2)
 */

package com.alumno.decasport;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.io.Serializable;
import com.google.gson.annotations.SerializedName;

// Artículo del catálogo: tabla de SQLite y objeto JSON de la API
@Entity(tableName = "productos")
public class Producto implements Serializable {

    @PrimaryKey
    @NonNull
    // En la API puede llamarse "codigo" o "id"
    @SerializedName(value = "codigo", alternate = {"id"})
    private String codigo = "";
    private String nombre;
    private String tipo;
    private String imagen;
    private double precio;
    // En la API puede llamarse "existencias" o "cantidad"
    @SerializedName(value = "existencias", alternate = {"cantidad"})
    private int existencias;

    // Room y Gson crean el objeto vacío y luego lo rellenan
    public Producto() {
    }

    @NonNull
    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(@NonNull String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public int getExistencias() {
        return existencias;
    }

    public void setExistencias(int existencias) {
        this.existencias = existencias;
    }
}