package com.alumno.decasport.viewmodel;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import androidx.lifecycle.LiveData;

import com.alumno.decasport.AppDatabase;
import com.alumno.decasport.Partner;
import com.alumno.decasport.PartnerDao;
import com.alumno.decasport.PartnerDto;
import com.alumno.decasport.RetrofitClient;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import retrofit2.Response;

public class PartnerRepository {

    public enum Estado { SINCRONIZANDO, OK, SIN_CONEXION, ERROR }

    public interface Resultado { void onEstado(Estado estado); }

    private final Context context;
    private final PartnerDao dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public PartnerRepository(Context context) {
        this.context = context.getApplicationContext();
        this.dao = AppDatabase.getDatabase(this.context).partnerDao();
    }

    public LiveData<List<Partner>> observarPartners() {
        return dao.observarTodos();
    }

    /** ¿Hay conexión? -> GET /clientes -> actualizar SQLite. */
    public void sincronizar(Resultado cb) {
        executor.execute(() -> {
            if (!hayConexion()) {
                cb.onEstado(Estado.SIN_CONEXION);      // se usa la copia local
                return;
            }
            try {
                // Cambia getApiService() por el método real de tu RetrofitClient
                Response<List<PartnerDto>> r =
                        RetrofitClient.getApiService().getPartners().execute();
                if (r.isSuccessful() && r.body() != null) {
                    guardar(r.body());
                    cb.onEstado(Estado.OK);
                } else {
                    cb.onEstado(Estado.ERROR);
                }
            } catch (Exception e) {
                // Red "conectada" pero servidor inaccesible: también copia local
                cb.onEstado(Estado.SIN_CONEXION);
            }
        });
    }

    public void insertarManual(Partner p, Runnable alTerminar) {
        executor.execute(() -> {
            dao.insertar(p);
            if (alTerminar != null) alTerminar.run();
        });
    }

    private void guardar(List<PartnerDto> remotos) {
        String hoy = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        for (PartnerDto dto : remotos) {
            Partner existente = dao.buscarPorIdRemoto(dto.id);
            Partner nuevo = dto.toEntity();
            if (existente == null) {
                nuevo.fechaAlta = hoy;
                nuevo.exportado = true;     // ya está en el servidor
                dao.insertar(nuevo);
            } else {
                // Actualiza lo que manda la API y conserva id, nif, fechaAlta y exportado
                existente.nombre = nuevo.nombre;
                existente.contacto = nuevo.contacto;
                existente.direccion = nuevo.direccion;
                existente.telefono = nuevo.telefono;
                existente.email = nuevo.email;
                dao.actualizar(existente);
            }
        }
    }

    private boolean hayConexion() {
        ConnectivityManager cm =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        Network red = cm.getActiveNetwork();
        if (red == null) return false;
        NetworkCapabilities caps = cm.getNetworkCapabilities(red);
        return caps != null
                && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }
}