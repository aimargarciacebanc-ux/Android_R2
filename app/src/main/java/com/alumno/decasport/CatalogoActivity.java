/**
 * Pantalla del catálogo: lee los productos de SQLite y los muestra en una lista.
 * Mientras no hay API, si la tabla está vacía mete 10 productos de prueba.
 * Autor: Aimar (Reto 2)
 */

package com.alumno.decasport;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class CatalogoActivity extends AppCompatActivity {

    private ListView listaProductos;
    private TextView txtTotal;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_catalogo);

        listaProductos = findViewById(R.id.listaProductos);
        txtTotal = findViewById(R.id.txtTotal);
        db = AppDatabase.getDatabase(this);

        cargarProductos();
    }

    // Lee los productos de SQLite fuera de la pantalla y luego los muestra
    private void cargarProductos() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            // Si la tabla está vacía, metemos los productos de prueba
            if (db.productoDao().contar() == 0) {
                db.productoDao().insertarTodos(productosDePrueba());
            }

            List<Producto> productos = db.productoDao().obtenerTodos();

            // Texto de cada fila de la lista
            List<String> filas = new ArrayList<>();
            for (Producto p : productos) {
                filas.add(p.getNombre() + "\n" + p.getTipo() + " · " + p.getPrecio() + " € · Stock: " + p.getExistencias());
            }

            // Los cambios en pantalla se hacen en el hilo principal
            runOnUiThread(() -> {
                ArrayAdapter<String> adaptador = new ArrayAdapter<>(this,
                        android.R.layout.simple_list_item_1, filas);
                listaProductos.setAdapter(adaptador);
                txtTotal.setText(getString(R.string.total_productos) + " " + productos.size());
            });
        });
    }

    // Productos del Reto 1 para probar sin la API
    private List<Producto> productosDePrueba() {
        List<Producto> lista = new ArrayList<>();
        lista.add(crearProducto("RUN-ZAP-001", "Zapatillas running Aero 2", "Running", 89.90, 59));
        lista.add(crearProducto("RUN-CAM-001", "Camiseta técnica Breeze", "Running", 19.95, 117));
        lista.add(crearProducto("MON-MOC-001", "Mochila de montaña 30L", "Montaña", 59.90, 54));
        lista.add(crearProducto("MON-BOT-001", "Botas de senderismo Pirineo", "Montaña", 119.00, 26));
        lista.add(crearProducto("MON-CHA-001", "Chaqueta impermeable", "Montaña", 84.90, 24));
        lista.add(crearProducto("FIT-MAN-001", "Mancuernas 10 kg (par)", "Fitness", 39.90, 18));
        lista.add(crearProducto("FIT-ESB-001", "Esterilla de yoga", "Fitness", 16.95, 50));
        lista.add(crearProducto("FUT-BAL-001", "Balón de fútbol talla 5", "Fútbol", 22.90, 42));
        lista.add(crearProducto("CIC-CAS-001", "Casco de ciclismo", "Ciclismo", 49.90, 33));
        lista.add(crearProducto("NAT-GAF-001", "Gafas de natación", "Natación", 12.95, 88));
        return lista;
    }

    private Producto crearProducto(String codigo, String nombre, String tipo, double precio, int existencias) {
        Producto p = new Producto();
        p.setCodigo(codigo);
        p.setNombre(nombre);
        p.setTipo(tipo);
        p.setPrecio(precio);
        p.setExistencias(existencias);
        return p;
    }
}