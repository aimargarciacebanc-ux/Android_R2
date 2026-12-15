package com.alumno.decasport.viewmodel;

import android.app.Application;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.alumno.decasport.AppDatabase;
import com.alumno.decasport.DetallePedido;
import com.alumno.decasport.ExportadorJSON;
import com.alumno.decasport.Pedido;
import com.alumno.decasport.R;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Contiene la lógica y el estado de GestionActivity.
 * No conoce ningún View: solo expone LiveData que la Activity observa.
 */
public class GestionViewModel extends AndroidViewModel {

    private interface Tarea { String ejecutar() throws Exception; }

    private final ExecutorService hilo = Executors.newSingleThreadExecutor();
    private final AppDatabase db;
    private volatile boolean ocupado;

    private final MutableLiveData<String> estado = new MutableLiveData<>("");

    public GestionViewModel(@NonNull Application app) {
        super(app);
        db = AppDatabase.getDatabase(app);
    }

    // ---- Lo que la Activity puede observar (solo lectura) ----
    public LiveData<String> getEstado() { return estado; }

    private String str(int id, Object... args) { return getApplication().getString(id, args); }

    // ---- Ejecutor genérico: hilo de fondo + bandera "ocupado" + mensaje ----
    private void ejecutar(Tarea tarea) {
        if (ocupado) return;
        ocupado = true;
        estado.setValue(str(R.string.procesando));
        hilo.execute(() -> {
            try {
                String resultado = tarea.ejecutar();
                ocupado = false;
                estado.postValue(resultado);
            } catch (Exception e) {
                ocupado = false;
                estado.postValue(str(R.string.gestion_error, e.getMessage()));
            }
        });
    }

    // ---- Historial ----
    public void consultarPedidos() {
        ejecutar(() -> {
            List<Pedido> datos = db.gestionDao().pedidosDelDia(LocalDate.now().toString());
            StringBuilder b = new StringBuilder(str(R.string.gestion_total_pedidos, datos.size()));
            for (Pedido p : datos) {
                b.append("\nPedido ").append(p.id).append(" | Partner ").append(p.partnerId)
                        .append(" | ").append(String.format(java.util.Locale.getDefault(), "%.2f €", p.totalCentimos / 100.0));
                for (DetallePedido d : db.gestionDao().detalles(p.id))
                    b.append("\n  ").append(d.nombreProducto).append(" x ").append(d.cantidad);
            }
            return b.toString();
        });
    }

    // ---- Exportar ----
    public void consultarPendientes() {
        ejecutar(() -> str(R.string.gestion_nuevos, db.gestionDao().nuevosPartners().size())
                + "\n" + str(R.string.gestion_total_pedidos,
                db.gestionDao().pedidosDelDia(LocalDate.now().toString()).size()));
    }

    public void exportarJson(Uri carpeta) {
        ejecutar(() -> ExportadorJSON.exportar(getApplication(), db, carpeta).mensaje);
    }

    public void avisarSinSelector() { estado.setValue(str(R.string.gestion_sin_selector)); }

    @Override protected void onCleared() {
        hilo.shutdown();
    }
}