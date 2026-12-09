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
            DatosPrueba.cargarProductosSiFaltan(db);
            List<Producto> productos = db.productoDao().obtenerTodos();

            runOnUiThread(() -> {
                productosMostrados = productos;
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
            total += cantidad * p.getPrecio();
        }
        txtTotalPedido.setText(String.format(Locale.getDefault(), "%.2f €", total));
    }

    // Arma la lista de líneas del pedido (solo productos con cantidad > 0) y muestra el resumen
    private void confirmarPedido() {
        List<LineaPedido> lineas = new ArrayList<>();
        double total = 0;

        for (Producto p : productosMostrados) {
            int cantidad = cantidades.getOrDefault(p.getCodigo(), 0);
            if (cantidad > 0) {
                LineaPedido linea = new LineaPedido(p, cantidad);
                lineas.add(linea);
                total += linea.getSubtotal();
            }
        }

        if (lineas.isEmpty()) {
            Toast.makeText(this, R.string.sin_productos_seleccionados, Toast.LENGTH_SHORT).show();
            return;
        }

        mostrarResumen(lineas, total);
    }

    // Muestra un resumen simple del pedido antes de confirmarlo
    private void mostrarResumen(List<LineaPedido> lineas, double total) {
        StringBuilder resumen = new StringBuilder();
        for (LineaPedido linea : lineas) {
            resumen.append(linea.getCantidad())
                    .append(" x ")
                    .append(linea.getProducto().getNombre())
                    .append(" — ")
                    .append(String.format(Locale.getDefault(), "%.2f €", linea.getSubtotal()))
                    .append("\n");
        }
        resumen.append("\n").append(getString(R.string.total_pedido))
                .append(" ").append(String.format(Locale.getDefault(), "%.2f €", total));

        new AlertDialog.Builder(this)
                .setTitle(R.string.confirmar_pedido)
                .setMessage(resumen.toString())
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    // Aquí engancharía el siguiente paso del flujo (pago, guardar pedido, etc.)
                    Toast.makeText(this, R.string.pedido_confirmado, Toast.LENGTH_LONG).show();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}