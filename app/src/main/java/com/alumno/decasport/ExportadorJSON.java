package com.alumno.decasport;

import android.content.Context;
import android.net.Uri;
import android.provider.DocumentsContract;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class ExportadorJSON {
    private ExportadorJSON() {}

    // Antes devolvía solo un String; ahora también las rutas de los 2 ficheros creados,
    // para poder adjuntarlos a un email automáticamente.
    public static ResultadoExportacion exportar(Context context, AppDatabase db, Uri carpeta) throws Exception {
        GestionDao dao = db.gestionDao();
        String fecha = LocalDate.now().toString();
        JSONArray partners = new JSONArray(), pedidos = new JSONArray();
        List<Long> ids = new ArrayList<>();
        db.beginTransaction();
        try {
            for (Partner p : dao.nuevosPartners()) {
                partners.put(new JSONObject().put("id_partner", p.id).put("nombre", p.nombre)
                        .put("nif", p.nif).put("direccion", p.direccion).put("telefono", p.telefono)
                        .put("email", p.email).put("fecha_alta", p.fechaAlta));
                ids.add(p.id);
            }
            for (Pedido p : dao.pedidosDelDia(fecha)) {
                JSONArray lineas = new JSONArray();
                for (DetallePedido d : dao.detalles(p.id)) {
                    lineas.put(new JSONObject().put("id_detalle", d.id).put("codigo_producto", d.codigoProducto)
                            .put("nombre_producto", d.nombreProducto).put("cantidad", d.cantidad)
                            .put("precio_unitario", d.precioCentimos / 100.0)
                            .put("subtotal", d.precioCentimos * (long)d.cantidad / 100.0));
                }
                pedidos.put(new JSONObject().put("id_pedido", p.id).put("id_partner", p.partnerId)
                        .put("fecha", p.fecha).put("total", p.totalCentimos / 100.0).put("detalle", lineas));
            }
            db.setTransactionSuccessful();
        } finally { db.endTransaction(); }
        String sufijo = fecha + "_" + UUID.randomUUID().toString().substring(0,8) + ".json";
        Uri raiz = DocumentsContract.buildDocumentUriUsingTree(carpeta, DocumentsContract.getTreeDocumentId(carpeta));
        Uri a = null, b = null;
        try {
            a = crear(context, raiz, "partners_" + sufijo);
            escribir(context, a, partners);
            b = crear(context, raiz, "pedidos_" + sufijo);
            escribir(context, b, pedidos);
            if (!ids.isEmpty()) dao.marcarExportados(ids);
        } catch (Exception e) {
            borrar(context, a); borrar(context, b); throw e;
        }
        String mensaje = partners.length() + " partners y " + pedidos.length() + " pedidos exportados.\nArchivos: partners_" + sufijo + " y pedidos_" + sufijo;
        return new ResultadoExportacion(mensaje, a, b);
    }

    private static Uri crear(Context c, Uri raiz, String nombre) throws Exception {
        Uri uri = DocumentsContract.createDocument(c.getContentResolver(), raiz, "application/json", nombre);
        if (uri == null) throw new java.io.IOException("No se pudo crear " + nombre);
        return uri;
    }
    private static void escribir(Context c, Uri uri, JSONArray datos) throws Exception {
        try (OutputStream out = c.getContentResolver().openOutputStream(uri, "w")) {
            if (out == null) throw new java.io.IOException("No se pudo abrir el archivo");
            out.write(datos.toString(2).getBytes(StandardCharsets.UTF_8));
        }
    }
    private static void borrar(Context c, Uri uri) {
        if (uri != null) try { DocumentsContract.deleteDocument(c.getContentResolver(), uri); } catch (Exception ignored) {}
    }
}