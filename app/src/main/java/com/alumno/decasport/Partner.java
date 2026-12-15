package com.alumno.decasport;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "partners",
        indices = {@Index(value = "idRemoto", unique = true)})
public class Partner {
    @PrimaryKey(autoGenerate = true) public long id;
    public Integer idRemoto;
    public String nombre, nif, contacto, direccion, telefono, email, fechaAlta;
    public boolean exportado;

    // Los partners que vienen de la API no tienen NIF: entonces solo se ve el nombre
    @Override public String toString() { return nif == null ? nombre : nombre + " (" + nif + ")"; }
}