package com.alumno.decasport.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.alumno.decasport.Partner;

import java.util.List;

public class PartnersViewModel extends AndroidViewModel {

    private final PartnerRepository repo;
    public final LiveData<List<Partner>> partners;
    private final MutableLiveData<PartnerRepository.Estado> estado = new MutableLiveData<>();

    public PartnersViewModel(@NonNull Application app) {
        super(app);
        repo = new PartnerRepository(app);
        partners = repo.observarPartners();
        sincronizar();                       // una vez al crearse el ViewModel
    }

    public LiveData<PartnerRepository.Estado> getEstado() { return estado; }

    public void sincronizar() {
        estado.setValue(PartnerRepository.Estado.SINCRONIZANDO);
        repo.sincronizar(estado::postValue);
    }
}