package com.alumno.decasport;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        // Recogemos el nombre y el rol que nos manda el login
        String usuario = getIntent().getStringExtra("usuario");
        String rol = getIntent().getStringExtra("rol");
        if (usuario == null || rol == null) { cerrarSesion(null); return; }

        // Ponemos el nombre del usuario en la barra de arriba
        TextView titulo = (TextView) findViewById(R.id.titulo);
        titulo.setText(getString(R.string.saludo_usuario, usuario));

        // El cliente ve "Productos y stock" y "Ventas y pedidos" (para poder comprar);
        // el resto son tareas internas de gestión comercial, así que se ocultan para el cliente
        if ("cliente".equals(rol)) {
            findViewById(R.id.agenda).setVisibility(View.GONE);
            findViewById(R.id.titulo_gestion).setVisibility(View.GONE);
            findViewById(R.id.clientes).setVisibility(View.GONE);
            findViewById(R.id.exportar_datos).setVisibility(View.GONE);
            findViewById(R.id.historial_pedidos).setVisibility(View.GONE);
            findViewById(R.id.albaranes).setVisibility(View.GONE);
            findViewById(R.id.facturas).setVisibility(View.GONE);
            findViewById(R.id.almacenes).setVisibility(View.GONE);
        }
    }

    // Todos los botones del menú llaman a este método (android:onClick en el layout)
    public void abrirComingSoon(View view) {
        Button boton = (Button) view;
        Intent i = new Intent(this, ComingSoonActivity.class);
        i.putExtra("titulo", boton.getText().toString());
        // El tag del botón (android:tag en el layout) dice qué sección es
        i.putExtra("seccion", (String) boton.getTag());
        startActivity(i);
    }
    public void abrirAgenda(View view) {
        startActivity(new Intent(this, AgendaActivity.class));
    }
    public void abrirGestion(View view) {
        Intent i = new Intent(this, GestionActivity.class);
        i.putExtra("modo", (String) view.getTag());
        startActivity(i);
    }
    public void abrirSeleccionArticulos(View view) {
        startActivity(new Intent(this, SeleccionArticulosActivity.class));
    }
    // Abre el catálogo de productos
    public void abrirCatalogo(View view) {
        Intent i = new Intent(this, CatalogoActivity.class);
        startActivity(i);
    }
    // Abre la ventana "Acerca de"
    public void lanzarAcercaDe(View view) {
        Intent i = new Intent(this, AcercaDeActivity.class);
        startActivity(i);
    }

    // Vuelve a la pantalla de login
    public void cerrarSesion(View view) {
        Intent i = new Intent(this, LoginActivity.class);
        startActivity(i);
        finish();
    }
}