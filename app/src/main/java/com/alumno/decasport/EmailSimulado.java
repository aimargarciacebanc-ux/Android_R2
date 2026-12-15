package com.alumno.decasport;

import android.app.Activity;
import android.util.Log;
import androidx.appcompat.app.AlertDialog;

public class EmailSimulado {

    public static void mostrar(Activity activity, Partner p, Runnable alCerrar) {
        String asunto = "Alta de partner en DecaSport";
        String cuerpo = "Hola " + p.nombre + ",\n\n"
                + "Hemos registrado tu alta como partner.\n"
                + "NIF: " + p.nif + "\n"
                + "Dirección: " + p.direccion + "\n"
                + "Teléfono: " + p.telefono + "\n\n"
                + "Gracias por confiar en nosotros.";

        Log.d("EMAIL_SIMULADO", "Para: " + p.email + " | Asunto: " + asunto + "\n" + cuerpo);

        new AlertDialog.Builder(activity)
                .setTitle("Email enviado (simulado)")
                .setMessage("Para: " + p.email + "\nAsunto: " + asunto + "\n\n" + cuerpo)
                .setCancelable(false)
                .setPositiveButton("Aceptar", (d, w) -> alCerrar.run())
                .show();
    }
}