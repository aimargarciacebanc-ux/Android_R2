/**
 * Pantalla de selección de artículos y cálculo del pedido: lee los productos de SQLite,
 * deja elegir cantidad por producto respetando el stock, y calcula el total en vivo.
 * Autor: [Tu nombre] (Reto 2)
 */
package com.alumno.decasport;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SeleccionArticulosActivity extends AppCompatActivity {

    private ListView listaSeleccion;
    private TextView txtTotalPedido;
    private AppDatabase db;

    // Productos que se ven ahora en la lista (igual que en CatalogoActivity)
    private List<Producto> productosMostrados = new ArrayList<>();
    // codigo del producto -> cantidad elegida por el usuario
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

        findViewById(R.id.btnConfirmarPedido).setOnClickListener(v -> confirmarPedido());

        cargarProductos();
    }

    // Trae todos los productos de SQLite (ya insertados por CatalogoActivity)
    private void cargarProductos() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Producto> productos;
            try { productos = db.productoDao().obtenerTodos(); }
            catch (Exception e) { runOnUiThread(() -> Toast.makeText(this, R.string.error_leer_datos, Toast.LENGTH_LONG).show()); return; }

            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                productosMostrados = productos;
                if (productos.isEmpty()) Toast.makeText(this, R.string.sin_catalogo, Toast.LENGTH_LONG).show();
                adapter = new PedidoAdapter(this, productos, cantidades, this::actualizarTotal);
                listaSeleccion.setAdapter(adapter);
                actualizarTotal();
            });
        });
    }

    // Recorre los productos mostrados y suma precio * cantidad de cada uno
    private void actualizarTotal() {
        double total = 0;
        for (Producto p : productosMostrados) {
            int cantidad = cantidades.getOrDefault(p.getCodigo(), 0);
            total += cantidad * (Math.round(p.getPrecio() * 100) / 100.0);
        }
        txtTotalPedido.setText(String.format(Locale.getDefault(), "%.2f €", total));
    }

    // Arma la lista de líneas del pedido (solo productos con cantidad > 0) y muestra el resumen
    private void confirmarPedido() {
        if (guardando) return;
        List<LineaPedido> lineas = new ArrayList<>();
        double total = 0;

        for (Producto p : productosMostrados) {
            int cantidad = cantidades.getOrDefault(p.getCodigo(), 0);
            if (cantidad > 0) {
                LineaPedido linea = new LineaPedido(p, cantidad);
                lineas.add(linea);
                total += cantidad * (Math.round(p.getPrecio() * 100) / 100.0);
            }
        }

        if (lineas.isEmpty()) {
            Toast.makeText(this, R.string.sin_productos_seleccionados, Toast.LENGTH_SHORT).show();
            return;
        }

        elegirPartner(lineas, total);
    }

    // Muestra un resumen simple del pedido antes de confirmarlo
    private void mostrarResumen(List<LineaPedido> lineas, double total, Partner partner) {
        StringBuilder resumen = new StringBuilder(partner.toString()).append("\n\n");
        for (LineaPedido linea : lineas) {
            resumen.append(linea.getCantidad())
                    .append(" x ")
                    .append(linea.getProducto().getNombre())
                    .append(" — ")
                    .append(String.format(Locale.getDefault(), "%.2f €", linea.getCantidad() * (Math.round(linea.getProducto().getPrecio() * 100) / 100.0)))
                    .append("\n");
        }
        resumen.append("\n").append(getString(R.string.total_pedido))
                .append(" ").append(String.format(Locale.getDefault(), "%.2f €", total));

        new AlertDialog.Builder(this)
                .setTitle(R.string.confirmar_pedido)
                .setMessage(resumen.toString())
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    guardarPedido(partner, lineas);
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
    private void elegirPartner(List<LineaPedido> lineas, double total) {
        guardando = true;
        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                List<Partner> partners = db.gestionDao().partners();
                runOnUiThread(() -> {
                    guardando = false;
                    if (isFinishing() || isDestroyed()) return;
                    if (partners.isEmpty()) {
                        Toast.makeText(this, R.string.sin_partners, Toast.LENGTH_LONG).show();
                        return;
                    }
                    String[] nombres = new String[partners.size()];
                    for (int i = 0; i < nombres.length; i++) nombres[i] = partners.get(i).toString();
                    new AlertDialog.Builder(this).setTitle(R.string.seleccionar_partner)
                        .setItems(nombres, (dialog, which) -> mostrarResumen(lineas, total, partners.get(which)))
                        .setNegativeButton(android.R.string.cancel, null).show();
                });
            } catch (Exception e) {
                runOnUiThread(() -> { guardando = false; Toast.makeText(this, R.string.error_leer_datos, Toast.LENGTH_LONG).show(); });
            }
        });
    }

    private void guardarPedido(Partner partner, List<LineaPedido> lineas) {
        if (guardando) return;
        guardando = true;
        findViewById(R.id.btnConfirmarPedido).setEnabled(false);
        Pedido pedido = new Pedido();
        pedido.partnerId = partner.id;
        pedido.fecha = java.time.LocalDate.now().toString();
        List<DetallePedido> detalles = new ArrayList<>();
        for (LineaPedido linea : lineas) {
            Producto producto = linea.getProducto();
            DetallePedido detalle = new DetallePedido();
            detalle.codigoProducto = producto.getCodigo();
            detalle.nombreProducto = producto.getNombre();
            detalle.cantidad = linea.getCantidad();
            detalle.precioCentimos = Math.round(producto.getPrecio() * 100);
            detalles.add(detalle);
        }
        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                long id = db.gestionDao().guardarPedido(pedido, detalles);
                runOnUiThread(() -> {
                    guardando = false;
                    if (isFinishing() || isDestroyed()) return;
                    cantidades.clear();
                    adapter.notifyDataSetChanged();
                    actualizarTotal();
                    findViewById(R.id.btnConfirmarPedido).setEnabled(true);
                    Toast.makeText(this, getString(R.string.pedido_confirmado) + " #" + id, Toast.LENGTH_LONG).show();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    guardando = false;
                    if (isFinishing() || isDestroyed()) return;
                    findViewById(R.id.btnConfirmarPedido).setEnabled(true);
                    Toast.makeText(this, getString(R.string.error_guardar_pedido) + ": " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }
}