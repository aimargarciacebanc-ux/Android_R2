package com.alumno.decasport.viewmodel;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.alumno.decasport.AppDatabase;
import com.alumno.decasport.Partner;
import com.alumno.decasport.PartnerDao;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AltaPartnerViewModel extends AndroidViewModel {

    private final MutableLiveData<Boolean> partnerGuardado = new MutableLiveData<>(false);

    private final PartnerDao partnerDao;
    private final LiveData<String> listadoPartners;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public AltaPartnerViewModel(@NonNull Application app) {
        super(app);
        partnerDao = AppDatabase.getDatabase(app).partnerDao();

        listadoPartners = Transformations.map(partnerDao.observarTodos(),
                lista -> "Partners guardados: " + lista.size());
    }

    public LiveData<String> getListadoPartners() { return listadoPartners; }
    public LiveData<Boolean> getPartnerGuardado() { return partnerGuardado; }

    public void guardarPartner(String nombre, String nif, String direccion,
                               String telefono, String email) {
        if (nombre.isEmpty() || nif.isEmpty()) return;

        executor.execute(() -> {
            Partner p = new Partner();
            p.nombre = nombre;
            p.nif = nif;
            p.direccion = direccion;
            p.telefono = telefono;
            p.email = email;
            p.fechaAlta = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            p.exportado = false;
            partnerDao.insertar(p);

            simularEmailConfirmacion(email);
            partnerGuardado.postValue(true);
        });
    }

    public void consumirPartnerGuardado() { partnerGuardado.setValue(false); }

    private void simularEmailConfirmacion(String email) {
        Log.d("AltaPartner", "Email de confirmación (simulado) enviado a " + email);
    }

    @Override
    protected void onCleared() { executor.shutdown(); }
}