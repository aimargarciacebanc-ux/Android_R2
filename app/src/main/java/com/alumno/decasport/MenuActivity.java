package com.alumno.decasport;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MenuActivity extends AppCompatActivity {

    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        db = AppDatabase.getDatabase(this);

        String usuario = getIntent().getStringExtra("usuario");
        String rol = getIntent().getStringExtra("rol");
        if (usuario == null || rol == null) { cerrarSesion(null); return; }

        TextView titulo = (TextView) findViewById(R.id.titulo);
        titulo.setText(getString(R.string.saludo_usuario, usuario));

        if ("cliente".equals(rol)) {
            findViewById(R.id.agenda).setVisibility(View.GONE);
            findViewById(R.id.titulo_gestion).setVisibility(View.GONE);
            findViewById(R.id.clientes).setVisibility(View.GONE);
            findViewById(R.id.exportar_datos).setVisibility(View.GONE);
            findViewById(R.id.historial_pedidos).setVisibility(View.GONE);
            findViewById(R.id.pedidos_guardados).setVisibility(View.GONE);
        }
    }

    // Lista de todos los pedidos para modificarlos o darlos de baja
    public void abrirPedidos(View view) {
        startActivity(new Intent(this, PedidosActivity.class));
    }

    public void abrirAgenda(View view) {
        Intent i = new Intent(this, AgendaActivity.class);
        i.putExtra("usuario", getIntent().getStringExtra("usuario"));
        startActivity(i);
    }
    public void abrirGestion(View view) {
        Intent i = new Intent(this, GestionActivity.class);
        i.putExtra("modo", (String) view.getTag());
        i.putExtra("usuario", getIntent().getStringExtra("usuario"));
        startActivity(i);
    }
    public void abrirSeleccionArticulos(View view) {
        Intent i = new Intent(this, SeleccionArticulosActivity.class);
        i.putExtra("comercial", getIntent().getStringExtra("usuario"));
        startActivity(i);
    }
    public void abrirCatalogo(View view) {
        Intent i = new Intent(this, CatalogoActivity.class);
        startActivity(i);
    }
    public void lanzarAcercaDe(View view) {
        Intent i = new Intent(this, AcercaDeActivity.class);
        startActivity(i);
    }

    // Envía por email los partners/pedidos pendientes del día, igual que al confirmar un pedido
    public void enviarADelegacion(View view) {
        Uri carpetaGuardada = EnvioDelegacionHelper.obtenerCarpetaGuardada(this);
        if (carpetaGuardada == null) {
            Toast.makeText(this, R.string.selecciona_carpeta_una_vez, Toast.LENGTH_LONG).show();
            EnvioDelegacionHelper.pedirCarpeta(this);
        } else {
            exportarYEnviarDesdeMenu(carpetaGuardada);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == EnvioDelegacionHelper.PETICION_CARPETA
                && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            Uri carpeta = data.getData();
            EnvioDelegacionHelper.guardarCarpeta(this, carpeta);
            exportarYEnviarDesdeMenu(carpeta);
        }
    }

    private void exportarYEnviarDesdeMenu(Uri carpeta) {
        Toast.makeText(this, R.string.generando_envio, Toast.LENGTH_SHORT).show();

        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                ResultadoExportacion resultado = ExportadorJSON.exportar(getApplicationContext(), db, carpeta);
                runOnUiThread(() -> EnvioDelegacionHelper.enviarEmailConAdjuntos(this, resultado,
                        getString(R.string.email_empresa),
                        getString(R.string.gestion_exportar),
                        resultado.mensaje));
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this,
                        getString(R.string.error_exportacion, e.getMessage()), Toast.LENGTH_LONG).show());
            }
        });
    }

    public void cerrarSesion(View view) {
        Intent i = new Intent(this, LoginActivity.class);
        startActivity(i);
        finish();
    }
}