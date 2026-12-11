package com.alumno.decasport;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "partners")
public class Partner {
    @PrimaryKey(autoGenerate = true) public long id;
    public String nombre, nif, direccion, telefono, email, fechaAlta;
    public boolean exportado;
    @Override public String toString() { return nombre + " (" + nif + ")"; }
}
