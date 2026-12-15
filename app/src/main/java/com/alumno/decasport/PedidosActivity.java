/**
 * Lista de todos los pedidos guardados en SQLite (consulta).
 * Al pulsar uno se abre para modificarlo o darlo de baja.
 * Autor: Aimar (Reto 2)
 */
package com.alumno.decasport;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class PedidosActivity extends AppCompatActivity {

    private AppDatabase db;
    private ListView listaPedidos;
    private TextView txtTotal;
    // Pedidos que se ven ahora en la lista (para saber cuál se ha pulsado)
    private List<PedidoConPartner> pedidosMostrados = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pedidos);

        db = AppDatabase.getDatabase(this);
        listaPedidos = findViewById(R.id.listaPedidos);
        txtTotal = findViewById(R.id.txtTotal);

        listaPedidos.setOnItemClickListener((parent, view, position, id) -> {
            Intent i = new Intent(this, EditarPedidoActivity.class);
            i.putExtra("pedidoId", pedidosMostrados.get(position).id);
            startActivity(i);
        });

        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());
    }

    // Se carga cada vez que se vuelve a la pantalla, para ver los cambios hechos en un pedido
    @Override
    protected void onResume() {
        super.onResume();
        cargarPedidos();
    }

    private void cargarPedidos() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<PedidoConPartner> pedidos = db.mantenimientoDao().pedidos();

            List<String> filas = new ArrayList<>();
            for (PedidoConPartner p : pedidos) {
                filas.add(getString(R.string.fila_pedido, p.id, p.fecha, p.partner, p.totalCentimos / 100.0));
            }

            runOnUiThread(() -> {
                pedidosMostrados = pedidos;
                listaPedidos.setAdapter(new ArrayAdapter<>(this,
                        android.R.layout.simple_list_item_1, filas));
                if (pedidos.isEmpty()) {
                    txtTotal.setText(R.string.sin_pedidos);
                } else {
                    txtTotal.setText(getString(R.string.total_pedidos_lista, pedidos.size()));
                }
            });
        });
    }
}
