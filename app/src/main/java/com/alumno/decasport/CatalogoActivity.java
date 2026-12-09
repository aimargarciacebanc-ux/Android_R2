/**
 * Pantalla del catálogo: lee los productos de SQLite y los muestra en una lista.
 * Mientras no hay API, si la tabla está vacía mete 10 productos de prueba.
 * Autor: Aimar (Reto 2)
 */

package com.alumno.decasport;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CatalogoActivity extends AppCompatActivity {

    private Spinner spinnerTipos;
    private ListView listaProductos;
    private TextView txtTotal;
    private AppDatabase db;
    // Productos que se ven ahora en la lista (para saber cuál se ha pulsado)
    private List<Producto> productosMostrados = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_catalogo);

        spinnerTipos = findViewById(R.id.spinnerTipos);
        listaProductos = findViewById(R.id.listaProductos);
        txtTotal = findViewById(R.id.txtTotal);
        db = AppDatabase.getDatabase(this);

        // Al pulsar un artículo, se abre su ficha
        listaProductos.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Producto p = productosMostrados.get(position);
                Intent i = new Intent(CatalogoActivity.this, FichaArticuloActivity.class);
                i.putExtra("codigo", p.getCodigo());
                startActivity(i);
            }
        });

        cargarTipos();
    }

    // Rellena el desplegable con "Todos" y los tipos que hay en SQLite
    private void cargarTipos() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            // Si la tabla está vacía, metemos los productos de prueba
            DatosPrueba.cargarProductosSiFaltan(db);

            List<String> tipos = new ArrayList<>();
            tipos.add(getString(R.string.todos));
            tipos.addAll(db.productoDao().obtenerTipos());

            runOnUiThread(() -> {
                ArrayAdapter<String> adaptador = new ArrayAdapter<>(this,
                        android.R.layout.simple_spinner_item, tipos);
                adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerTipos.setAdapter(adaptador);

                // Al elegir un tipo, se recarga la lista
                spinnerTipos.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        if (position == 0) {
                            cargarProductos(null);
                        } else {
                            cargarProductos(tipos.get(position));
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                });
            });
        });
    }

    // Muestra los productos de un tipo. Si el tipo es null, muestra todos
    private void cargarProductos(String tipo) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Producto> productos;
            if (tipo == null) {
                productos = db.productoDao().obtenerTodos();
            } else {
                productos = db.productoDao().obtenerPorTipo(tipo);
            }

            // Texto de cada fila: nombre, precio con 2 decimales y stock
            List<String> filas = new ArrayList<>();
            for (Producto p : productos) {
                filas.add(p.getNombre() + "\n"
                        + String.format(Locale.getDefault(), "%.2f €", p.getPrecio())
                        + " · Stock: " + p.getExistencias());
            }

            // Los cambios en pantalla se hacen en el hilo principal
            runOnUiThread(() -> {
                productosMostrados = productos;
                ArrayAdapter<String> adaptador = new ArrayAdapter<>(this,
                        android.R.layout.simple_list_item_1, filas);
                listaProductos.setAdapter(adaptador);
                txtTotal.setText(getString(R.string.total_productos) + " " + productos.size());
            });
        });
    }
}