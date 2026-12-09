package com.alumno.decasport;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// Pantalla "Acerca de" (como en el ejercicio de crear nuevas actividades)
public class AcercaDeActivity extends AppCompatActivity {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.acercade);
    }

    public void llamar(View view) {
        Intent i = new Intent(Intent.ACTION_DIAL,
                Uri.fromParts("tel", getString(R.string.telefono_empresa), null));
        abrirIntent(i);
    }

    public void enviarCorreo(View view) {
        Intent i = new Intent(Intent.ACTION_SENDTO,
                Uri.fromParts("mailto", getString(R.string.email_empresa), null));
        abrirIntent(i);
    }

    public void abrirMapa(View view) {
        String direccion = getString(R.string.direccion_empresa);
        Intent i = new Intent(Intent.ACTION_VIEW,
                Uri.parse("geo:0,0?q=" + Uri.encode(direccion)));
        try {
            startActivity(i);
        } catch (ActivityNotFoundException e) {
            // Si no hay aplicación de mapas, probamos con el navegador.
            Intent web = new Intent(Intent.ACTION_VIEW, Uri.parse(
                    "https://www.google.com/maps/search/?api=1&query=" + Uri.encode(direccion)));
            abrirIntent(web);
        }
    }

    private void abrirIntent(Intent i) {
        try {
            startActivity(i);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.error_app_externa, Toast.LENGTH_SHORT).show();
        }
    }

    // Botón "Volver": cerramos esta pantalla y volvemos al menú
    public void volver(View view) {
        finish();
    }
}
