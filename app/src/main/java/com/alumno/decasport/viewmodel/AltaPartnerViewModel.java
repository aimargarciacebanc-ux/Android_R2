package com.alumno.decasport.viewmodel;

import android.app.Application;
import android.util.Patterns;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.alumno.decasport.AppDatabase;
import com.alumno.decasport.Partner;
import com.alumno.decasport.PartnerDao;
import com.alumno.decasport.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AltaPartnerViewModel extends AndroidViewModel {

    // Partner recién guardado (para enseñar el email simulado); null si no hay ninguno nuevo
    private final MutableLiveData<Partner> partnerGuardado = new MutableLiveData<>(null);

    private final PartnerDao partnerDao;
    private final LiveData<String> listadoPartners;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public AltaPartnerViewModel(@NonNull Application app) {
        super(app);
        partnerDao = AppDatabase.getDatabase(app).partnerDao();

        listadoPartners = Transformations.map(partnerDao.observarTodos(),
                lista -> app.getString(R.string.gestion_total_partners, lista.size()));
    }

    public LiveData<String> getListadoPartners() { return listadoPartners; }
    public LiveData<Partner> getPartnerGuardado() { return partnerGuardado; }

    // Devuelve false si falta algún dato o el email no es válido (la Activity avisa)
    public boolean guardarPartner(String nombre, String nif, String direccion,
                                  String telefono, String email, String comercial) {
        if (nombre.isEmpty() || nif.isEmpty() || direccion.isEmpty() || telefono.isEmpty()
                || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return false;
        }

        executor.execute(() -> {
            Partner p = new Partner();
            p.nombre = nombre;
            p.nif = nif;
            p.direccion = direccion;
            p.telefono = telefono;
            p.email = email;
            p.comercial = comercial;
            p.fechaAlta = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            p.exportado = false;
            partnerDao.insertar(p);
            partnerGuardado.postValue(p);
        });
        return true;
    }

    public void consumirPartnerGuardado() { partnerGuardado.setValue(null); }

    @Override
    protected void onCleared() { executor.shutdown(); }
}