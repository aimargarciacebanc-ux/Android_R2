/**
 * Ficha de un artículo: recibe su código desde el catálogo, lo busca en SQLite
 * y muestra código, nombre, tipo, imagen, precio y existencias.
 * Autor: Aimar (Reto 2)
 */
package com.alumno.decasport;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class FichaArticuloActivity extends AppCompatActivity {

    private TextView txtNombre, txtCodigo, txtTipo, txtPrecio, txtExistencias;
    private ImageView imgArticulo;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ficha_articulo);

        txtNombre = findViewById(R.id.txtNombre);
        txtCodigo = findViewById(R.id.txtCodigo);
        txtTipo = findViewById(R.id.txtTipo);
        txtPrecio = findViewById(R.id.txtPrecio);
        txtExistencias = findViewById(R.id.txtExistencias);
        imgArticulo = findViewById(R.id.imgArticulo);
        Button btnVolver = findViewById(R.id.btnVolver);
        db = AppDatabase.getDatabase(this);

        // Botón "Volver": cierra la ficha y vuelve al catálogo
        btnVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Código del artículo que nos manda el catálogo
        String codigo = getIntent().getStringExtra("codigo");
        cargarArticulo(codigo);
    }

    // Busca el artículo en SQLite fuera de la pantalla y luego lo muestra
    private void cargarArticulo(String codigo) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Producto p = db.productoDao().obtenerPorCodigo(codigo);

            runOnUiThread(() -> {
                // Si no existe, avisamos y volvemos al catálogo
                if (p == null) {
                    Toast.makeText(this, R.string.articulo_no_encontrado, Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                txtNombre.setText(p.getNombre());
                txtCodigo.setText(getString(R.string.codigo) + " " + p.getCodigo());
                txtTipo.setText(getString(R.string.tipo) + " " + p.getTipo());
                txtPrecio.setText(getString(R.string.precio) + " "
                        + String.format(Locale.getDefault(), "%.2f €", p.getPrecio()));
                txtExistencias.setText(getString(R.string.existencias) + " " + p.getExistencias());

                // Busca la foto en res/drawable por su nombre. Si no está, se queda el icono genérico
                if (p.getImagen() != null) {
                    int idImagen = getResources().getIdentifier(p.getImagen(), "drawable", getPackageName());
                    if (idImagen != 0) {
                        imgArticulo.setImageResource(idImagen);
                    }
                }
            });
        });
    }
}