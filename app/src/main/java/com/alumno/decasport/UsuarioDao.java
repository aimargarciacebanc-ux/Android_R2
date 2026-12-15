package com.alumno.decasport;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

@Dao
public interface UsuarioDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    void registrarUsuario(Usuario usuario);

    @Query("SELECT contrasena FROM usuarios WHERE usuario = :nombre")
    String obtenerContrasena(String nombre);

    @Query("SELECT * FROM usuarios WHERE usuario = :nombre LIMIT 1")
    Usuario buscarPorUsuario(String nombre);

    @Query("SELECT rol FROM usuarios WHERE usuario = :nombre")
    String obtenerRol(String nombre);

}
