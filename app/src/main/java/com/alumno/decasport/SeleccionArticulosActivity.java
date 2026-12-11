/**
 * Pantalla de selección de artículos y cálculo del pedido.
 * Lee los productos de SQLite, permite elegir cantidades,
 * seleccionar un partner y abrir el resumen del pedido.
 * Autores: Hugo Rayo y Mikel Villa (Reto 2).
 */
package com.alumno.decasport;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SeleccionArticulosActivity extends AppCompatActivity {

    private ListView listaSeleccion;
    private TextView txtTotalPedido;
    private AppDatabase db;

    private List<Producto> productosMostrados = new ArrayList<>();
    private final Map<String, Integer> cantidades = new HashMap<>();

    private PedidoAdapter adapter;
    private boolean guardando;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seleccion_articulos);

        listaSeleccion = findViewById(R.id.listaSeleccion);
        txtTotalPedido = findViewById(R.id.txtTotalPedido);

        db = AppDatabase.getDatabase(this);

        findViewById(R.id.btnConfirmarPedido)
                .setOnClickListener(v -> confirmarPedido());

        cargarProductos();
    }

    // Carga los productos almacenados en SQLite
    private void cargarProductos() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                DatosPrueba.cargarProductosSiFaltan(db);

                List<Producto> productos =
                        db.productoDao().obtenerTodos();

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;

                    productosMostrados = productos;

                    if (productos.isEmpty()) {
                        Toast.makeText(this,
                                R.string.sin_catalogo,
                                Toast.LENGTH_LONG).show();
                    }

                    adapter = new PedidoAdapter(
                            this,
                            productos,
                            cantidades,
                            this::actualizarTotal
                    );

                    listaSeleccion.setAdapter(adapter);
                    actualizarTotal();
                });

            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this,
                                R.string.error_leer_datos,
                                Toast.LENGTH_LONG).show());
            }
        });
    }

    // Calcula el total del pedido
    private void actualizarTotal() {
        double total = 0;

        for (Producto p : productosMostrados) {
            int cantidad =
                    cantidades.getOrDefault(p.getCodigo(), 0);

            total += cantidad *
                    (Math.round(p.getPrecio() * 100) / 100.0);
        }

        txtTotalPedido.setText(
                String.format(
                        Locale.getDefault(),
                        "%.2f €",
                        total
                )
        );
    }

    // Recoge los productos seleccionados
    private void confirmarPedido() {

        if (guardando) return;

        ArrayList<LineaPedido> lineas = new ArrayList<>();
        double total = 0;

        for (Producto p : productosMostrados) {

            int cantidad =
                    cantidades.getOrDefault(p.getCodigo(), 0);

            if (cantidad > 0) {

                LineaPedido linea =
                        new LineaPedido(p, cantidad);

                lineas.add(linea);

                total += cantidad *
                        (Math.round(p.getPrecio() * 100) / 100.0);
            }
        }

        if (lineas.isEmpty()) {

            Toast.makeText(this,
                    R.string.sin_productos_seleccionados,
                    Toast.LENGTH_SHORT).show();

            return;
        }

        elegirPartner(lineas, total);
    }

    // Selecciona un partner almacenado en SQLite
    private void elegirPartner(
            ArrayList<LineaPedido> lineas,
            double total) {

        guardando = true;

        AppDatabase.databaseWriteExecutor.execute(() -> {

            try {

                List<Partner> partners =
                        db.gestionDao().partners();

                runOnUiThread(() -> {

                    guardando = false;

                    if (isFinishing() || isDestroyed()) return;

                    if (partners.isEmpty()) {

                        Toast.makeText(this,
                                R.string.sin_partners,
                                Toast.LENGTH_LONG).show();

                        return;
                    }

                    String[] nombres =
                            new String[partners.size()];

                    for (int i = 0; i < nombres.length; i++) {
                        nombres[i] = partners.get(i).toString();
                    }

                    new AlertDialog.Builder(this)
                            .setTitle(R.string.seleccionar_partner)
                            .setItems(nombres, (dialog, which) ->
                                    mostrarResumen(
                                            lineas,
                                            total,
                                            partners.get(which)
                                    ))
                            .setNegativeButton(
                                    android.R.string.cancel,
                                    null
                            )
                            .show();
                });

            } catch (Exception e) {

                runOnUiThread(() -> {

                    guardando = false;

                    Toast.makeText(this,
                            R.string.error_leer_datos,
                            Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    // Abre la pantalla de resumen creada por Hugo
    private void mostrarResumen(
            ArrayList<LineaPedido> lineas,
            double total,
            Partner partner) {

        String numeroPedido = "PED-" +
                new SimpleDateFormat(
                        "yyyyMMddHHmmss",
                        Locale.getDefault()
                ).format(new Date());

        String fecha =
                new SimpleDateFormat(
                        "dd/MM/yyyy HH:mm",
                        Locale.getDefault()
                ).format(new Date());

        Intent i = new Intent(
                this,
                ResumenPedidoActivity.class
        );

        i.putExtra("numeroPedido", numeroPedido);
        i.putExtra("fecha", fecha);
        i.putExtra("total", total);
        i.putExtra("lineas", lineas);
        i.putExtra("partnerId", (long) partner.id);
        i.putExtra("partnerNombre", partner.toString());

        startActivity(i);
    }
}