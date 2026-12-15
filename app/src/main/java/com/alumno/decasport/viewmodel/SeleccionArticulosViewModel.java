package com.alumno.decasport.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.alumno.decasport.AppDatabase;
import com.alumno.decasport.DatosPrueba;
import com.alumno.decasport.LineaPedido;
import com.alumno.decasport.Partner;
import com.alumno.decasport.Producto;
import com.alumno.decasport.R;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Estado de la pantalla de selección de artículos:
 * productos cargados, cantidades elegidas y total. Sobrevive a la rotación.
 */
public class SeleccionArticulosViewModel extends AndroidViewModel {

    private final AppDatabase db;

    // Se crea UNA vez y se le pasa al adapter: así las cantidades no se pierden al girar.
    private final Map<String, Integer> cantidades = new HashMap<>();

    private final MutableLiveData<List<Producto>> productos = new MutableLiveData<>();
    private final MutableLiveData<Double> total = new MutableLiveData<>(0.0);

    // Eventos de un solo uso (la Activity los consume tras mostrarlos)
    private final MutableLiveData<Integer> mensaje = new MutableLiveData<>();
    private final MutableLiveData<List<Partner>> partnersParaElegir = new MutableLiveData<>();

    private boolean cargado;            // solo se toca desde el hilo principal
    private volatile boolean guardando;

    public SeleccionArticulosViewModel(@NonNull Application app) {
        super(app);
        db = AppDatabase.getDatabase(app);
    }

    // ---- Observables ----
    public LiveData<List<Producto>> getProductos() { return productos; }
    public LiveData<Double> getTotal() { return total; }
    public LiveData<Integer> getMensaje() { return mensaje; }
    public LiveData<List<Partner>> getPartnersParaElegir() { return partnersParaElegir; }
    public void consumirMensaje() { mensaje.setValue(null); }
    public void consumirPartnersParaElegir() { partnersParaElegir.setValue(null); }

    public Map<String, Integer> getCantidades() { return cantidades; }

    // ---- Carga de productos (solo la primera vez) ----
    public void cargarProductos() {
        if (cargado) return;
        cargado = true;
        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                DatosPrueba.cargarProductosSiFaltan(db);
                List<Producto> lista = db.productoDao().obtenerTodos();
                if (lista.isEmpty()) mensaje.postValue(R.string.sin_catalogo);
                total.postValue(calcularTotal(lista));
                productos.postValue(lista);
            } catch (Exception e) {
                cargado = false; // permite reintentar
                mensaje.postValue(R.string.error_leer_datos);
            }
        });
    }

    // ---- Total ----
    /** Lo llama el adapter (hilo principal) cada vez que cambia una cantidad. */
    public void recalcularTotal() {
        total.setValue(calcularTotal(productos.getValue()));
    }

    private double calcularTotal(List<Producto> lista) {
        double suma = 0;
        if (lista == null) return suma;
        for (Producto p : lista) {
            int cantidad = cantidades.getOrDefault(p.getCodigo(), 0);
            suma += cantidad * (Math.round(p.getPrecio() * 100) / 100.0);
        }
        return suma;
    }

    // ---- Líneas del pedido ----
    public ArrayList<LineaPedido> lineasSeleccionadas() {
        ArrayList<LineaPedido> lineas = new ArrayList<>();
        List<Producto> lista = productos.getValue();
        if (lista == null) return lineas;
        for (Producto p : lista) {
            int cantidad = cantidades.getOrDefault(p.getCodigo(), 0);
            if (cantidad > 0) lineas.add(new LineaPedido(p, cantidad));
        }
        return lineas;
    }

    public double totalPedido() { return calcularTotal(productos.getValue()); }

    // ---- Partners para el diálogo de selección ----
    public void cargarPartnersParaElegir() {
        if (guardando) return;
        guardando = true;
        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                List<Partner> partners = db.gestionDao().partners();
                guardando = false;
                if (partners.isEmpty()) mensaje.postValue(R.string.sin_partners);
                else partnersParaElegir.postValue(partners);
            } catch (Exception e) {
                guardando = false;
                mensaje.postValue(R.string.error_leer_datos);
            }
        });
    }
}