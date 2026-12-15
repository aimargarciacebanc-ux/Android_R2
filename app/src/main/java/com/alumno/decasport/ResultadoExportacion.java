/**
 * Resultado de una exportación: el mensaje resumen (igual que antes) más las
 * ubicaciones exactas de los ficheros generados, para poder adjuntarlos a un email.
 * Autor: Hugo Rayo (Reto 2)
 */
package com.alumno.decasport;

import android.net.Uri;

public class ResultadoExportacion {
    public final String mensaje;
    public final Uri archivoPartners;
    public final Uri archivoPedidos;

    public ResultadoExportacion(String mensaje, Uri archivoPartners, Uri archivoPedidos) {
        this.mensaje = mensaje;
        this.archivoPartners = archivoPartners;
        this.archivoPedidos = archivoPedidos;
    }
}