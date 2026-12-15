package com.alumno.decasport;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// Pantalla de presentación de la empresa. Se usa de dos formas:
// - Justo después del login: hace de bienvenida y su botón entra al menú.
// - Desde el botón "Acerca de" del menú: su botón solo vuelve atrás.
public class AcercaDeActivity extends AppCompatActivity {

    // Usuario y rol que llegan del login (null si se abre desde el menú)
    private String usuario;
    private String rol;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.acercade);

        usuario = getIntent().getStringExtra("usuario");
        rol = getIntent().getStringExtra("rol");

        // Si venimos del login, cambian el título y el texto del botón
        if (usuario != null) {
            TextView titulo = findViewById(R.id.txtTituloPresentacion);
            titulo.setText(R.string.presentacion);
            Button boton = findViewById(R.id.btnVolver);
            boton.setText(R.string.entrar);
        }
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

    // Botón de abajo: si venimos del login entra al menú; si no, vuelve al menú que ya estaba abierto
    public void volver(View view) {
        if (usuario != null) {
            Intent i = new Intent(this, MenuActivity.class);
            i.putExtra("usuario", usuario);
            i.putExtra("rol", rol);
            startActivity(i);
        }
        finish();
    }
}
