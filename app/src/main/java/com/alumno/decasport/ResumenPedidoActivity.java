package com.alumno.decasport;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ResumenPedidoActivity extends AppCompatActivity {

    private AppDatabase db;
    private String numeroPedido, fecha, comercial, partnerNombre;
    private long partnerId;
    private double total;
    private ArrayList<LineaPedido> lineas;
    private boolean pedidoGuardado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resumen_pedido);

        db = AppDatabase.getDatabase(this);

        numeroPedido = getIntent().getStringExtra("numeroPedido");
        fecha = getIntent().getStringExtra("fecha");
        total = getIntent().getDoubleExtra("total", 0);
        partnerId = getIntent().getLongExtra("partnerId", -1);
        partnerNombre = getIntent().getStringExtra("partnerNombre");
        comercial = getIntent().getStringExtra("comercial");
        @SuppressWarnings("unchecked")
        ArrayList<LineaPedido> lineasExtra = (ArrayList<LineaPedido>) getIntent().getSerializableExtra("lineas");
        lineas = lineasExtra != null ? lineasExtra : new ArrayList<>();

        TextView txtNumeroPedido = findViewById(R.id.txtNumeroPedido);
        TextView txtFechaPedido = findViewById(R.id.txtFechaPedido);
        TextView txtComercial = findViewById(R.id.txtComercial);
        TextView txtPartner = findViewById(R.id.txtPartner);
        TextView txtImporteTotal = findViewById(R.id.txtImporteTotal);
        ListView listaResumen = findViewById(R.id.listaResumen);

        txtNumeroPedido.setText(getString(R.string.numero_pedido) + " " + numeroPedido);
        txtFechaPedido.setText(getString(R.string.fecha_pedido) + " " + fecha);
        // Ya no son textos de prueba: viene el comercial logueado y el partner elegido
        txtComercial.setText(getString(R.string.comercial) + " "
                + (comercial != null ? comercial : getString(R.string.comercial_valor_prueba)));
        txtPartner.setText(getString(R.string.partner) + " "
                + (partnerNombre != null ? partnerNombre : getString(R.string.partner_valor_prueba)));
        txtImporteTotal.setText(String.format(Locale.getDefault(), "%.2f €", total));

        listaResumen.setAdapter(new ResumenAdapter(this, lineas));

        findViewById(R.id.btnConfirmarDefinitivo).setOnClickListener(v -> confirmarYEnviar());
        findViewById(R.id.btnVolverSeleccion).setOnClickListener(v -> finish());
    }

    // Primero guarda el pedido en SQLite (solo la primera vez que se pulsa);
    // luego sigue con el flujo de exportar/enviar email
    private void confirmarYEnviar() {
        if (pedidoGuardado) {
            continuarConCarpeta();
            return;
        }
        if (partnerId <= 0) {
            Toast.makeText(this, R.string.sin_partners, Toast.LENGTH_LONG).show();
            return;
        }

        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                Pedido pedido = new Pedido();
                pedido.partnerId = partnerId;
                pedido.fecha = LocalDate.now().toString(); // mismo formato que usa ExportadorJSON

                List<DetallePedido> detalles = new ArrayList<>();
                for (LineaPedido linea : lineas) {
                    DetallePedido d = new DetallePedido();
                    d.codigoProducto = linea.getProducto().getCodigo();
                    d.nombreProducto = linea.getProducto().getNombre();
                    d.cantidad = linea.getCantidad();
                    d.precioCentimos = Math.round(linea.getProducto().getPrecio() * 100);
                    detalles.add(d);
                }

                db.gestionDao().guardarPedido(pedido, detalles);

                runOnUiThread(() -> {
                    pedidoGuardado = true;
                    continuarConCarpeta();
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, R.string.error_guardar_pedido, Toast.LENGTH_LONG).show());
            }
        });
    }

    private void continuarConCarpeta() {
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
                            + getString(R.string.comercial) + " " + (comercial != null ? comercial : "") + "\n"
                            + getString(R.string.partner) + " " + (partnerNombre != null ? partnerNombre : "") + "\n"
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