/**
 * Rutas de la API REST del grupo que usa la app.
 * Autor: Aimar (Reto 2)
 */
package com.alumno.decasport;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;

public interface ApiService {

    // Lista de artículos del catálogo
    @GET("productos")
    Call<List<Producto>> obtenerProductos();

    @GET("clientes")
    Call<List<PartnerDto>> getPartners();
}