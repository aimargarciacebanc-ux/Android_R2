package com.alumno.decasport.viewmodel;

import static com.alumno.decasport.seguridad.PasswordUtils.verificarHash;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.alumno.decasport.AppDatabase;
import com.alumno.decasport.UsuarioDao;


public class LoginViewModel extends AndroidViewModel {

    public enum Resultado { ERROR, CAMPOS_VACIOS, NO_EXISTE, CONTRASENA_INCORRECTA }
    private final UsuarioDao usuarioDao;
    private final MutableLiveData<Resultado> resultado = new MutableLiveData<>();
    private final MutableLiveData<NavEvent> navEvent = new MutableLiveData<>();

    public LiveData<NavEvent> getNavEvent() {
        return navEvent;
    }

    public void onNavigationHandled() {
        navEvent.setValue(null);
    }

    public LoginViewModel(@NonNull Application application) {
        super(application);
        usuarioDao = AppDatabase.getDatabase(application).usuarioDao();
    }

    public LiveData<Resultado> getResultado() {
        return resultado;
    }

    public void login(String usr, String contrasena) {
        if (usr.isEmpty() || contrasena.isEmpty()) {
            resultado.setValue(Resultado.CAMPOS_VACIOS);
            return;
        }

        AppDatabase.databaseWriteExecutor.execute(() -> {
            String usrNrm = usr.toLowerCase();
            char[] psw = contrasena.toCharArray();

            try {
                if (usuarioDao.buscarPorUsuario(usrNrm) == null) {
                    resultado.postValue(Resultado.NO_EXISTE);
                    return;
                }

                String hash = usuarioDao.obtenerContrasena(usrNrm);
                if (!verificarHash(psw, hash)) {
                    resultado.postValue(Resultado.CONTRASENA_INCORRECTA);
                    return;
                }

                String rol = usuarioDao.obtenerRol(usrNrm);
                navEvent.postValue(new NavEvent.IrAInicio(usrNrm, rol));
            } catch (Exception e) {
                resultado.postValue(Resultado.ERROR);
                Log.e("DATABASE ERROR", e.toString());
            }
        });
    }

    public void registro() { navEvent.setValue(new NavEvent.IrARegistro()); }
}