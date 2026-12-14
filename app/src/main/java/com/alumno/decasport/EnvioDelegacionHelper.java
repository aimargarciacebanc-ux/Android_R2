/**
 * Lógica común para enviar el pedido/exportación por email: guarda la carpeta
 * elegida por el usuario (solo se pide una vez) y arma el Intent de email con
 * los JSON adjuntos. La usan tanto ResumenPedidoActivity (al confirmar un pedido)
 * como el botón "Enviar a delegación" del menú (envío manual).
 * Autor: Hugo Rayo (Reto 2)
 */
package com.alumno.decasport;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import java.util.ArrayList;

public final class EnvioDelegacionHelper {

    private static final String PREFS = "DecaSportPrefs";
    private static final String CLAVE_CARPETA = "carpeta_exportacion";
    public static final int PETICION_CARPETA = 300;

    private EnvioDelegacionHelper() {}

    public static Uri obtenerCarpetaGuardada(Context context) {
        String guardada = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(CLAVE_CARPETA, null);
        return guardada == null ? null : Uri.parse(guardada);
    }

    public static void guardarCarpeta(Activity activity, Uri carpeta) {
        activity.getContentResolver().takePersistableUriPermission(carpeta,
                Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(CLAVE_CARPETA, carpeta.toString())
                .apply();
    }

    public static void pedirCarpeta(Activity activity) {
        activity.startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE), PETICION_CARPETA);
    }

    // Construye y lanza el Intent de email con los 2 JSON adjuntos
    public static void enviarEmailConAdjuntos(Activity activity, ResultadoExportacion resultado,
                                              String destinatario, String asunto, String cuerpo) {
        ArrayList<Uri> adjuntos = new ArrayList<>();
        if (resultado.archivoPartners != null) adjuntos.add(resultado.archivoPartners);
        if (resultado.archivoPedidos != null) adjuntos.add(resultado.archivoPedidos);

        Intent intentEmail = new Intent(Intent.ACTION_SEND_MULTIPLE);
        intentEmail.setType("message/rfc822");
        intentEmail.putExtra(Intent.EXTRA_EMAIL, new String[]{destinatario});
        intentEmail.putExtra(Intent.EXTRA_SUBJECT, asunto);
        intentEmail.putExtra(Intent.EXTRA_TEXT, cuerpo);
        intentEmail.putParcelableArrayListExtra(Intent.EXTRA_STREAM, adjuntos);
        intentEmail.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        try {
            activity.startActivity(Intent.createChooser(intentEmail,
                    activity.getString(R.string.enviar_pedido_email)));
        } catch (Exception e) {
            Toast.makeText(activity, R.string.error_app_externa, Toast.LENGTH_SHORT).show();
        }
    }
}