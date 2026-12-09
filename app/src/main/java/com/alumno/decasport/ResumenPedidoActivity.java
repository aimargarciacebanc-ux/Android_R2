/**
 * Pantalla final de resumen antes de confirmar el pedido: nº de pedido, fecha, comercial,
 * partner, detalle de artículos (código, cantidad, precio) e importe total.
 * Comercial y partner son valores de prueba fijos hasta que exista el módulo de Clientes.
 * Autor: Hugo Rayo (Reto 2)
 */
package com.alumno.decasport;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class ResumenPedidoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resumen_pedido);

        String numeroPedido = getIntent().getStringExtra("numeroPedido");
        String fecha = getIntent().getStringExtra("fecha");
        double total = getIntent().getDoubleExtra("total", 0);
        @SuppressWarnings("unchecked")
        ArrayList<LineaPedido> lineas = (ArrayList<LineaPedido>) getIntent().getSerializableExtra("lineas");

        TextView txtNumeroPedido = findViewById(R.id.txtNumeroPedido);
        TextView txtFechaPedido = findViewById(R.id.txtFechaPedido);
        TextView txtComercial = findViewById(R.id.txtComercial);
        TextView txtPartner = findViewById(R.id.txtPartner);
        TextView txtImporteTotal = findViewById(R.id.txtImporteTotal);
        ListView listaResumen = findViewById(R.id.listaResumen);

        txtNumeroPedido.setText(getString(R.string.numero_pedido) + " " + numeroPedido);
        txtFechaPedido.setText(getString(R.string.fecha_pedido) + " " + fecha);
        // Comercial y partner: texto de prueba fijo hasta que exista el módulo de Clientes
        txtComercial.setText(getString(R.string.comercial) + " " + getString(R.string.comercial_valor_prueba));
        txtPartner.setText(getString(R.string.partner) + " " + getString(R.string.partner_valor_prueba));
        txtImporteTotal.setText(String.format(Locale.getDefault(), "%.2f €", total));

        if (lineas != null) {
            listaResumen.setAdapter(new ResumenAdapter(this, lineas));
        }

        // Confirmación definitiva del pedido
        findViewById(R.id.btnConfirmarDefinitivo).setOnClickListener(v -> {
            // Aquí engancharía el guardado real del pedido en la base de datos (siguiente paso del flujo)
            Toast.makeText(this, R.string.pedido_confirmado, Toast.LENGTH_LONG).show();
            finish();
        });

        // Vuelve a la pantalla de selección sin confirmar nada
        findViewById(R.id.btnVolverSeleccion).setOnClickListener(v -> finish());
    }
}