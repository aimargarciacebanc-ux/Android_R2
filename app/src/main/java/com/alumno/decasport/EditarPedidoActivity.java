/**
 * Detalle de un pedido para consultarlo, modificarlo o darlo de baja.
 * Se abre al pulsar un pedido en la lista de pedidos.
 * Al pulsar una línea se cambia su cantidad (0 la quita) y el total se recalcula.
 * Solo se pueden cambiar los pedidos de hoy: los de días anteriores ya se han enviado
 * a la delegación.
 * Autor: Aimar (Reto 2)
 */
package com.alumno.decasport;

import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EditarPedidoActivity extends AppCompatActivity {

    private AppDatabase db;
    private long idPedido;
    // Líneas del pedido con las cantidades que se van cambiando (no se guardan hasta pulsar Guardar)
    private List<DetallePedido> lineas = new ArrayList<>();
    private boolean editable;

    private ListView listaLineas;
    private TextView txtCabecera, txtAviso, txtAyuda, txtTotal;
    private Button btnGuardar, btnBaja;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar_pedido);

        db = AppDatabase.getDatabase(this);
        idPedido = getIntent().getLongExtra("pedidoId", -1);

        TextView titulo = findViewById(R.id.txtTitulo);
        titulo.setText(getString(R.string.editar_pedido, idPedido));
        listaLineas = findViewById(R.id.listaLineas);
        txtCabecera = findViewById(R.id.txtCabecera);
        txtAviso = findViewById(R.id.txtAviso);
        txtAyuda = findViewById(R.id.txtAyuda);
        txtTotal = findViewById(R.id.txtTotal);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnBaja = findViewById(R.id.btnBaja);

        listaLineas.setOnItemClickListener((parent, view, position, id) -> {
            if (editable) cambiarCantidad(position);
        });
        btnGuardar.setOnClickListener(v -> guardarCambios());
        btnBaja.setOnClickListener(v -> confirmarBaja());
        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());

        // Si se ha girado la pantalla, se recuperan las cantidades que se estaban cambiando
        int[] cantidadesGuardadas = null;
        if (savedInstanceState != null) {
            cantidadesGuardadas = savedInstanceState.getIntArray("cantidades");
        }
        cargarPedido(cantidadesGuardadas);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        int[] cantidades = new int[lineas.size()];
        for (int i = 0; i < lineas.size(); i++) {
            cantidades[i] = lineas.get(i).cantidad;
        }
        outState.putIntArray("cantidades", cantidades);
    }

    private void cargarPedido(int[] cantidadesGuardadas) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            PedidoConPartner pedido = db.mantenimientoDao().pedidoPorId(idPedido);
            List<DetallePedido> datos = db.mantenimientoDao().lineasDePedido(idPedido);

            runOnUiThread(() -> {
                if (pedido == null) {
                    Toast.makeText(this, R.string.error_leer_datos, Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }
                lineas = datos;
                if (cantidadesGuardadas != null && cantidadesGuardadas.length == lineas.size()) {
                    for (int i = 0; i < lineas.size(); i++) {
                        lineas.get(i).cantidad = cantidadesGuardadas[i];
                    }
                }

                txtCabecera.setText(getString(R.string.cabecera_pedido, pedido.fecha, pedido.partner));

                // Solo los pedidos de hoy (la fecha se guarda como yyyy-MM-dd)
                editable = LocalDate.now().toString().equals(pedido.fecha);
                if (!editable) {
                    txtAviso.setText(R.string.pedido_ya_enviado);
                    txtAviso.setVisibility(View.VISIBLE);
                    txtAyuda.setVisibility(View.GONE);
                    btnGuardar.setVisibility(View.GONE);
                    btnBaja.setVisibility(View.GONE);
                }
                mostrarLineas();
            });
        });
    }

    // Pinta las líneas con su subtotal y el total del pedido
    private void mostrarLineas() {
        List<String> filas = new ArrayList<>();
        long totalCentimos = 0;
        for (DetallePedido d : lineas) {
            if (d.cantidad == 0) {
                filas.add(getString(R.string.linea_quitada, d.nombreProducto));
            } else {
                long subtotal = d.precioCentimos * d.cantidad;
                filas.add(getString(R.string.fila_linea, d.nombreProducto, d.cantidad, subtotal / 100.0));
                totalCentimos += subtotal;
            }
        }
        listaLineas.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, filas));
        txtTotal.setText(getString(R.string.importe_total) + " "
                + String.format(Locale.getDefault(), "%.2f €", totalCentimos / 100.0));
    }

    // Diálogo con un número para cambiar la cantidad de una línea
    private void cambiarCantidad(int posicion) {
        DetallePedido linea = lineas.get(posicion);

        EditText edtCantidad = new EditText(this);
        edtCantidad.setInputType(InputType.TYPE_CLASS_NUMBER);
        edtCantidad.setFilters(new InputFilter[]{new InputFilter.LengthFilter(4)}); // como mucho 9999
        edtCantidad.setText(String.valueOf(linea.cantidad));

        new AlertDialog.Builder(this)
                .setTitle(linea.nombreProducto)
                .setMessage(R.string.cambiar_cantidad)
                .setView(edtCantidad)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    String texto = edtCantidad.getText().toString().trim();
                    if (texto.isEmpty()) return;
                    linea.cantidad = Integer.parseInt(texto);
                    mostrarLineas();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void guardarCambios() {
        // Un pedido sin ninguna línea no tiene sentido: para eso está la baja
        boolean quedaAlguna = false;
        for (DetallePedido d : lineas) {
            if (d.cantidad > 0) quedaAlguna = true;
        }
        if (!quedaAlguna) {
            Toast.makeText(this, R.string.pedido_sin_lineas, Toast.LENGTH_LONG).show();
            return;
        }

        AppDatabase.databaseWriteExecutor.execute(() -> {
            db.mantenimientoDao().guardarCambiosPedido(idPedido, lineas);
            runOnUiThread(() -> {
                Toast.makeText(this, R.string.pedido_modificado, Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    // Antes de borrar se pide confirmación
    private void confirmarBaja() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dar_baja)
                .setMessage(getString(R.string.confirmar_baja_pedido, idPedido))
                .setPositiveButton(android.R.string.ok, (dialog, which) -> darDeBaja())
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void darDeBaja() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            db.mantenimientoDao().borrarPedido(idPedido);
            runOnUiThread(() -> {
                Toast.makeText(this, R.string.pedido_dado_baja, Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }
}
