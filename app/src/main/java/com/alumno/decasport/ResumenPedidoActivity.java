package com.alumno.decasport;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class ResumenPedidoActivity extends AppCompatActivity {

    private static final String PREFS = "DecaSportPrefs";
    private static final String CLAVE_CARPETA = "carpeta_exportacion";
    private static final int PETICION_CARPETA = 300;

    private AppDatabase db;
    private String numeroPedido, fecha;
    private double total;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resumen_pedido);

        db = AppDatabase.getDatabase(this);

        numeroPedido = getIntent().getStringExtra("numeroPedido");
        fecha = getIntent().getStringExtra("fecha");
        total = getIntent().getDoubleExtra("total", 0);
        @SuppressWarnings("unchecked")
        ArrayList<LineaPedido> lineas = (ArrayList<LineaPedido>) getIntent().getSerializableExtra("lineas");

        TextView txtNumeroPedido = findViewById(R.id.txtNumeroPedido);
        TextView txtFechaPedido = findViewById(R.id.txtFechaPedido);
        TextView txtComercial = findViewById(R.id.txtComercial);
        TextView txtPartner = findViewById(R.id.txtPartner);
        TextView txtImporteTotal = findViewById(R.id.txtImporteTotal);
        ListView listaResumen = findViewById(R.id.listaResumen);

        txtNumeroPedido.setText(getString(R.string.numero_pedido) + " " + numeroPedido);
        txtFechaPedido.setText(getString(R.string.fecha_pedido) + " " + fecha);
        // Comercial y partner: texto de prueba fijo hasta que exista el módulo de Clientes
        txtComercial.setText(getString(R.string.comercial) + " " + getString(R.string.comercial_valor_prueba));
        txtPartner.setText(getString(R.string.partner) + " " + getString(R.string.partner_valor_prueba));
        txtImporteTotal.setText(String.format(Locale.getDefault(), "%.2f €", total));

        if (lineas != null) {
            listaResumen.setAdapter(new ResumenAdapter(this, lineas));
        }

        findViewById(R.id.btnConfirmarDefinitivo).setOnClickListener(v -> confirmarYEnviar());
        findViewById(R.id.btnVolverSeleccion).setOnClickListener(v -> finish());
    }

    // Punto de entrada al confirmar: si es la primera vez, pide la carpeta; si no, la reutiliza
    private void confirmarYEnviar() {
        SharedPreferences prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String carpetaGuardada = prefs.getString(CLAVE_CARPETA, null);

        if (carpetaGuardada == null) {
            // Primera vez: se pide la carpeta una sola vez; luego queda guardada
            Toast.makeText(this, R.string.selecciona_carpeta_una_vez, Toast.LENGTH_LONG).show();
            startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE), PETICION_CARPETA);
        } else {
            exportarYEnviarEmail(Uri.parse(carpetaGuardada));
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PETICION_CARPETA && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            Uri carpeta = data.getData();

            // Permiso permanente sobre la carpeta, para no tener que volver a pedirla nunca más
            getContentResolver().takePersistableUriPermission(carpeta,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);

            getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putString(CLAVE_CARPETA, carpeta.toString())
                    .apply();

            exportarYEnviarEmail(carpeta);
        }
    }

    // Genera los JSON (reutilizando el exportador de Mikel) y, con el resultado, abre el email
    private void exportarYEnviarEmail(Uri carpeta) {
        Toast.makeText(this, R.string.generando_envio, Toast.LENGTH_SHORT).show();

        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                ResultadoExportacion resultado = ExportadorJSON.exportar(getApplicationContext(), db, carpeta);
                runOnUiThread(() -> abrirEmailConAdjuntos(resultado));
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this,
                        getString(R.string.error_exportacion, e.getMessage()), Toast.LENGTH_LONG).show());
            }
        });
    }

    // Abre el cliente de email con destinatario, asunto, cuerpo estructurado y los 2 JSON adjuntos
    private void abrirEmailConAdjuntos(ResultadoExportacion resultado) {
        String cuerpo = getString(R.string.numero_pedido) + " " + numeroPedido + "\n"
                + getString(R.string.fecha_pedido) + " " + fecha + "\n"
                + getString(R.string.comercial) + " " + getString(R.string.comercial_valor_prueba) + "\n"
                + getString(R.string.partner) + " " + getString(R.string.partner_valor_prueba) + "\n"
                + getString(R.string.importe_total) + " " + String.format(Locale.getDefault(), "%.2f €", total);

        ArrayList<Uri> adjuntos = new ArrayList<>();
        if (resultado.archivoPartners != null) adjuntos.add(resultado.archivoPartners);
        if (resultado.archivoPedidos != null) adjuntos.add(resultado.archivoPedidos);

        Intent intentEmail = new Intent(Intent.ACTION_SEND_MULTIPLE);
        intentEmail.setType("message/rfc822");
        intentEmail.putExtra(Intent.EXTRA_EMAIL, new String[]{getString(R.string.email_empresa)});
        intentEmail.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.asunto_pedido, numeroPedido));
        intentEmail.putExtra(Intent.EXTRA_TEXT, cuerpo);
        intentEmail.putParcelableArrayListExtra(Intent.EXTRA_STREAM, adjuntos);
        intentEmail.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        try {
            startActivity(Intent.createChooser(intentEmail, getString(R.string.enviar_pedido_email)));
            Toast.makeText(this, R.string.pedido_confirmado, Toast.LENGTH_LONG).show();
            finish();
        } catch (Exception e) {
            Toast.makeText(this, R.string.error_app_externa, Toast.LENGTH_SHORT).show();
        }
    }
}