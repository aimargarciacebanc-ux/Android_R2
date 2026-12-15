package com.alumno.decasport;

import com.google.gson.annotations.SerializedName;

public class PartnerDto {
    public int id;
    public String nombre;
    public String contacto;
    @SerializedName("correo") public String email;
    public String telefono;
    public DireccionDto direccion;

    public static class DireccionDto {
        public String calle;
        @SerializedName("codigo_postal") public String codigoPostal;
        @SerializedName("ciudad_provincia") public String ciudadProvincia;
    }

    /** Convierte el JSON de la API en la entidad local. */
    public Partner toEntity() {
        Partner p = new Partner();
        p.idRemoto = id;
        p.nombre = nombre;
        p.contacto = contacto;
        p.telefono = telefono;
        p.email = email;
        if (direccion != null) {
            p.direccion = direccion.calle + ", " + direccion.codigoPostal
                    + " " + direccion.ciudadProvincia;
        }
        return p;
    }
}