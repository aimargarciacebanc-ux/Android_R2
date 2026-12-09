/**
 * Pantalla de selección de artículos y cálculo del pedido: lee los productos de SQLite,
 * deja elegir cantidad por producto respetando el stock, y calcula el total en vivo.
 * Al confirmar, abre la pantalla de resumen final del pedido.
 * Autor: Hugo Rayo (Reto 2)
 */
package com.alumno.decasport;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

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

    // Arma la lista de líneas del pedido (solo productos con cantidad > 0)
    // y abre la pantalla de resumen final antes de confirmar
    private void confirmarPedido() {
        ArrayList<LineaPedido> lineas = new ArrayList<>();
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

        // Generamos nº de pedido y fecha para el resumen
        String numeroPedido = "PED-" + new SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault()).format(new Date());
        String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());

        Intent i = new Intent(this, ResumenPedidoActivity.class);
        i.putExtra("numeroPedido", numeroPedido);
        i.putExtra("fecha", fecha);
        i.putExtra("total", total);
        i.putExtra("lineas", lineas);
        startActivity(i);
    }
}