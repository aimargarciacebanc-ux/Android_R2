package com.alumno.decasport;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class ResumenPedidoActivity extends AppCompatActivity {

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
        txtComercial.setText(getString(R.string.comercial) + " " + getString(R.string.comercial_valor_prueba));
        txtPartner.setText(getString(R.string.partner) + " " + getString(R.string.partner_valor_prueba));
        txtImporteTotal.setText(String.format(Locale.getDefault(), "%.2f €", total));

        if (lineas != null) {
            listaResumen.setAdapter(new ResumenAdapter(this, lineas));
        }

        findViewById(R.id.btnConfirmarDefinitivo).setOnClickListener(v -> confirmarYEnviar());
        findViewById(R.id.btnVolverSeleccion).setOnClickListener(v -> finish());
    }

    private void confirmarYEnviar() {
        Uri carpetaGuardada = EnvioDelegacionHelper.obtenerCarpetaGuardada(this);
        if (carpetaGuardada == null) {
            Toast.makeText(this, R.string.selecciona_carpeta_una_vez, Toast.LENGTH_LONG).show();
            EnvioDelegacionHelper.pedirCarpeta(this);
        } else {
            exportarYEnviarEmail(carpetaGuardada);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == EnvioDelegacionHelper.PETICION_CARPETA
                && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            Uri carpeta = data.getData();
            EnvioDelegacionHelper.guardarCarpeta(this, carpeta);
            exportarYEnviarEmail(carpeta);
        }
    }

    private void exportarYEnviarEmail(Uri carpeta) {
        Toast.makeText(this, R.string.generando_envio, Toast.LENGTH_SHORT).show();

        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                ResultadoExportacion resultado = ExportadorJSON.exportar(getApplicationContext(), db, carpeta);
                runOnUiThread(() -> {
                    String cuerpo = getString(R.string.numero_pedido) + " " + numeroPedido + "\n"
                            + getString(R.string.fecha_pedido) + " " + fecha + "\n"
                            + getString(R.string.comercial) + " " + getString(R.string.comercial_valor_prueba) + "\n"
                            + getString(R.string.partner) + " " + getString(R.string.partner_valor_prueba) + "\n"
                            + getString(R.string.importe_total) + " " + String.format(Locale.getDefault(), "%.2f €", total);

                    EnvioDelegacionHelper.enviarEmailConAdjuntos(this, resultado,
                            getString(R.string.email_empresa),
                            getString(R.string.asunto_pedido, numeroPedido),
                            cuerpo);

                    Toast.makeText(this, R.string.pedido_confirmado, Toast.LENGTH_LONG).show();
                    finish();
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this,
                        getString(R.string.error_exportacion, e.getMessage()), Toast.LENGTH_LONG).show());
            }
        });
    }
}