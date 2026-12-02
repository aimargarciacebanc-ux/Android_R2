package com.alumno.decasport;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

@Dao
public interface UsuarioDao {

    @Insert
    void registrarUsuario(Usuario usuario);

    @Query("SELECT contrasena FROM usuarios WHERE usuario = :nombre")
    String obtenerContrasena(String nombre);

    @Query("SELECT rol FROM usuarios WHERE usuario = :nombre")
    String obtenerRol(String nombre);

}
