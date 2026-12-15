package com.alumno.decasport;

import android.app.Activity;
import android.util.Log;
import androidx.appcompat.app.AlertDialog;

public class EmailSimulado {

    // Muestra el email de bienvenida que se mandaría al nuevo partner (no se envía de verdad)
    public static void mostrar(Activity activity, Partner p, Runnable alCerrar) {
        String asunto = activity.getString(R.string.email_alta_asunto);
        String cuerpo = activity.getString(R.string.email_alta_cuerpo,
                p.nombre, p.nif, p.direccion, p.telefono);

        Log.d("EMAIL_SIMULADO", "Para: " + p.email + " | Asunto: " + asunto + "\n" + cuerpo);

        new AlertDialog.Builder(activity)
                .setTitle(R.string.email_simulado_titulo)
                .setMessage(activity.getString(R.string.email_para_asunto, p.email, asunto, cuerpo))
                .setCancelable(false)
                .setPositiveButton(android.R.string.ok, (d, w) -> alCerrar.run())
                .show();
    }
}