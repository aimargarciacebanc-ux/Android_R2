
/**
 * Pantalla de selección de artículos y cálculo del pedido.
 * Lee los productos de SQLite, permite elegir cantidades,
 * seleccionar un partner y abrir el resumen del pedido.
 * Autores: Hugo Rayo y Mikel Villa (Reto 2).
 */
package com.alumno.decasport;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.alumno.decasport.viewmodel.SeleccionArticulosViewModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SeleccionArticulosActivity extends AppCompatActivity {

    private ListView listaSeleccion;
    private TextView txtTotalPedido;
    private SeleccionArticulosViewModel vm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seleccion_articulos);

        listaSeleccion = findViewById(R.id.listaSeleccion);
        txtTotalPedido = findViewById(R.id.txtTotalPedido);
        vm = new ViewModelProvider(this).get(SeleccionArticulosViewModel.class);

        findViewById(R.id.btnConfirmarPedido).setOnClickListener(v -> confirmarPedido());

        // Lista: se vuelve a enlazar con las cantidades que guarda el ViewModel
        vm.getProductos().observe(this, productos ->
                listaSeleccion.setAdapter(new PedidoAdapter(
                        this, productos, vm.getCantidades(), vm::recalcularTotal)));

        vm.getTotal().observe(this, total ->
                txtTotalPedido.setText(String.format(
                        Locale.getDefault(), "%.2f €", total)));

        vm.getMensaje().observe(this, res -> {
            if (res == null) return;
            Toast.makeText(this, res, Toast.LENGTH_LONG).show();
            vm.consumirMensaje();
        });

        vm.getPartnersParaElegir().observe(this, partners -> {
            if (partners == null) return;
            vm.consumirPartnersParaElegir();
            mostrarDialogoPartners(partners);
        });

        vm.cargarProductos(); // solo carga la primera vez
    }

    // Comprueba que hay algo seleccionado y pide los partners
    private void confirmarPedido() {
        if (vm.lineasSeleccionadas().isEmpty()) {
            Toast.makeText(
                    this,
                    R.string.sin_productos_seleccionados,
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        vm.cargarPartnersParaElegir();
    }

    private void mostrarDialogoPartners(List<Partner> partners) {
        String[] nombres = new String[partners.size()];

        for (int i = 0; i < nombres.length; i++) {
            nombres[i] = partners.get(i).toString();
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.seleccionar_partner)
                .setItems(nombres, (dialog, which) ->
                        mostrarResumen(
                                vm.lineasSeleccionadas(),
                                vm.totalPedido(),
                                partners.get(which)))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    // Abre la pantalla de resumen creada por Hugo
    private void mostrarResumen(
            ArrayList<LineaPedido> lineas,
            double total,
            Partner partner) {

        String numeroPedido = "PED-" +
                new SimpleDateFormat(
                        "yyyyMMddHHmmss",
                        Locale.getDefault()
                ).format(new Date());

        String fecha =
                new SimpleDateFormat(
                        "dd/MM/yyyy HH:mm",
                        Locale.getDefault()
                ).format(new Date());

        Intent i = new Intent(this, ResumenPedidoActivity.class);
        i.putExtra("numeroPedido", numeroPedido);
        i.putExtra("fecha", fecha);
        i.putExtra("total", total);
        i.putExtra("lineas", lineas);
        i.putExtra("partnerId", (long) partner.id);
        i.putExtra("partnerNombre", partner.toString());
        i.putExtra("comercial", getIntent().getStringExtra("comercial"));

        startActivity(i);
    }
}
