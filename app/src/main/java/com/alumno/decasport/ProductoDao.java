/**
 * Consultas de la tabla "productos": guardar, leer, contar y vaciar.
 * Room genera el código de cada método al compilar.
 * Autor: Aimar (Reto 2)
 */

package com.alumno.decasport;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

// Consultas de la tabla productos
@Dao
public interface ProductoDao {

    // Guarda una lista de productos
    @Insert
    void insertarTodos(List<Producto> productos);

    // Devuelve todos los productos, ordenados por tipo y nombre
    @Query("SELECT * FROM productos ORDER BY tipo, nombre")
    List<Producto> obtenerTodos();

    // Cuenta cuántos productos hay
    @Query("SELECT COUNT(*) FROM productos")
    int contar();

    // Vacía la tabla
    @Query("DELETE FROM productos")
    void borrarTodo();


    // Lista de tipos sin repetir (Running, Montaña...), en orden alfabético
    @Query("SELECT DISTINCT tipo FROM productos ORDER BY tipo")
    List<String> obtenerTipos();

    // Artículos de un tipo, ordenados por nombre
    @Query("SELECT * FROM productos WHERE tipo = :tipo ORDER BY nombre")
    List<Producto> obtenerPorTipo(String tipo);

    // Un artículo por su código (para la ficha)
    @Query("SELECT * FROM productos WHERE codigo = :codigo LIMIT 1")
    Producto obtenerPorCodigo(String codigo);

}