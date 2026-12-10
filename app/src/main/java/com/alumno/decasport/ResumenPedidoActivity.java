/**
 * Pantalla final de resumen y confirmación del pedido.
 * Muestra los artículos, el partner y el importe total.
 * Guarda el pedido y sus detalles en SQLite.
 * Autores: Hugo Rayo y Mikel Villa (Reto 2).
 */

package com.alumno.decasport;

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
    private boolean guardando = false;
    private boolean pedidoGuardado = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resumen_pedido);

        db = AppDatabase.getDatabase(this);

        // Recogemos los datos del pedido
        String numeroPedido =
                getIntent().getStringExtra("numeroPedido");

        String fecha =
                getIntent().getStringExtra("fecha");

        double total =
                getIntent().getDoubleExtra("total", 0);

        long partnerId =
                getIntent().getLongExtra("partnerId", -1);

        String partnerNombre =
                getIntent().getStringExtra("partnerNombre");

        @SuppressWarnings("unchecked")
        ArrayList<LineaPedido> lineas =
                (ArrayList<LineaPedido>)
                        getIntent().getSerializableExtra("lineas");

        // Elementos de la pantalla
        TextView txtNumeroPedido =
                findViewById(R.id.txtNumeroPedido);

        TextView txtFechaPedido =
                findViewById(R.id.txtFechaPedido);

        TextView txtComercial =
                findViewById(R.id.txtComercial);

        TextView txtPartner =
                findViewById(R.id.txtPartner);

        TextView txtImporteTotal =
                findViewById(R.id.txtImporteTotal);

        ListView listaResumen =
                findViewById(R.id.listaResumen);

        // Mostramos los datos del pedido
        txtNumeroPedido.setText(
                getString(R.string.numero_pedido)
                        + " " + numeroPedido);

        txtFechaPedido.setText(
                getString(R.string.fecha_pedido)
                        + " " + fecha);

        txtComercial.setText(
                getString(R.string.comercial)
                        + " "
                        + getString(R.string.comercial_valor_prueba));

        // Mostramos el partner seleccionado en SQLite
        txtPartner.setText(
                getString(R.string.partner)
                        + " "
                        + (partnerNombre != null
                        ? partnerNombre
                        : ""));

        txtImporteTotal.setText(
                String.format(
                        Locale.getDefault(),
                        "%.2f €",
                        total));

        if (lineas != null) {
            listaResumen.setAdapter(
                    new ResumenAdapter(this, lineas));
        }

        // Confirmación definitiva del pedido
        findViewById(R.id.btnConfirmarDefinitivo)
                .setOnClickListener(v ->
                        guardarPedido(partnerId, lineas));

        // Volver sin guardar el pedido
        findViewById(R.id.btnVolverSeleccion)
                .setOnClickListener(v -> {
                    if (!guardando) {
                        finish();
                    }
                });
    }

    // Guarda el pedido y sus detalles en SQLite
    private void guardarPedido(
            long partnerId,
            ArrayList<LineaPedido> lineas) {

        if (guardando || pedidoGuardado) return;

        if (partnerId <= 0) {

            Toast.makeText(
                    this,
                    R.string.sin_partners,
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        if (lineas == null || lineas.isEmpty()) {

            Toast.makeText(
                    this,
                    R.string.sin_productos_seleccionados,
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        guardando = true;

        findViewById(R.id.btnConfirmarDefinitivo)
                .setEnabled(false);

        findViewById(R.id.btnVolverSeleccion)
                .setEnabled(false);

        // Creamos el pedido
        Pedido pedido = new Pedido();

        pedido.partnerId = partnerId;
        pedido.fecha = LocalDate.now().toString();

        // Creamos los detalles del pedido
        List<DetallePedido> detalles = new ArrayList<>();

        for (LineaPedido linea : lineas) {

            Producto producto = linea.getProducto();

            DetallePedido detalle = new DetallePedido();

            detalle.codigoProducto = producto.getCodigo();
            detalle.nombreProducto = producto.getNombre();
            detalle.cantidad = linea.getCantidad();

            detalle.precioCentimos =
                    Math.round(producto.getPrecio() * 100);

            detalles.add(detalle);
        }

        // Ejecutamos el guardado en segundo plano
        AppDatabase.databaseWriteExecutor.execute(() -> {

            try {

                long id = db.gestionDao()
                        .guardarPedido(pedido, detalles);

                runOnUiThread(() -> {

                    guardando = false;
                    pedidoGuardado = true;

                    if (isFinishing() || isDestroyed()) return;

                    Toast.makeText(
                            this,
                            getString(R.string.pedido_confirmado)
                                    + " #" + id,
                            Toast.LENGTH_LONG
                    ).show();

                    finish();

                });

            } catch (Exception e) {

                runOnUiThread(() -> {

                    guardando = false;

                    if (isFinishing() || isDestroyed()) return;

                    findViewById(R.id.btnConfirmarDefinitivo)
                            .setEnabled(true);

                    findViewById(R.id.btnVolverSeleccion)
                            .setEnabled(true);

                    Toast.makeText(
                            this,
                            getString(R.string.error_guardar_pedido)
                                    + ": " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
            }
        });
    }
}