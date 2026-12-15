/**
 * Pantalla del catálogo: al abrirse enseña la copia guardada en SQLite (o los productos de prueba
 * si no hay nada) y a la vez pide los productos a la API REST; si llegan, los guarda y refresca la lista.
 * Muestra los artículos con foto, filtrados por tipo, y abre su ficha al pulsarlos.
 * Autor: Aimar (Reto 2)
 */

package com.alumno.decasport;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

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

        // Primero se enseña lo guardado en SQLite (sin esperar a la red) y luego se actualiza desde la API
        cargarTipos();
        actualizarDesdeApi();
    }

    // Pide los productos a la API sin bloquear la pantalla (enqueue).
    // Si llegan, se guardan en SQLite; si falla, se queda la copia guardada que ya se está viendo
    private void actualizarDesdeApi() {
        txtTotal.setText(R.string.actualizando_catalogo);

        RetrofitClient.getApiService().obtenerProductos().enqueue(new Callback<List<Producto>>() {
            @Override
            public void onResponse(Call<List<Producto>> call, Response<List<Producto>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    guardarProductos(response.body());
                } else {
                    // La API ha contestado, pero con error (por ejemplo 404) o sin productos
                    Toast.makeText(CatalogoActivity.this,
                            getString(R.string.error_api) + " (HTTP " + response.code() + ")",
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<List<Producto>> call, Throwable t) {
                // No se ha podido llegar a la API (sin red, servidor apagado...)
                Toast.makeText(CatalogoActivity.this, R.string.sin_conexion_api, Toast.LENGTH_LONG).show();
            }
        });
    }

    // Sustituye los productos de SQLite por los de la API (fuera de la pantalla) y recarga la lista
    private void guardarProductos(List<Producto> productos) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                // La API no manda tipo ni foto: los completamos. Si un producto no se conoce, va a "Otros"
                for (Producto p : productos) {
                    DatosPrueba.completarDatosApi(p);
                    if (p.getTipo() == null) {
                        p.setTipo(getString(R.string.tipo_otros));
                    }
                }
                db.productoDao().borrarTodo();
                db.productoDao().insertarTodos(productos);
                runOnUiThread(() -> cargarTipos());
            } catch (Exception e) {
                // Por ejemplo, dos productos con el mismo código: seguimos con lo que haya guardado
                runOnUiThread(() -> {
                    Toast.makeText(this, R.string.error_api, Toast.LENGTH_LONG).show();
                    cargarTipos();
                });
            }
        });
    }

    // Rellena el desplegable con "Todos" y los tipos que hay en SQLite
    private void cargarTipos() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            // Si la tabla está vacía (nunca ha llegado nada de la API), metemos los de prueba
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

            // Los cambios en pantalla se hacen en el hilo principal
            runOnUiThread(() -> {
                productosMostrados = productos;
                // Cada fila con su foto, nombre, precio y stock (item_catalogo.xml)
                listaProductos.setAdapter(new CatalogoAdapter(this, productos));
                txtTotal.setText(getString(R.string.total_productos) + " " + productos.size());
            });
        });
    }
}