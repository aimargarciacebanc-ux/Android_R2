package com.alumno.decasport.viewmodel;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.alumno.decasport.AppDatabase;
import com.alumno.decasport.Usuario;
import com.alumno.decasport.UsuarioDao;
import com.alumno.decasport.seguridad.PasswordUtils;

public class RegistroViewModel extends AndroidViewModel {
    public enum Resultado { EXITO, CAMPOS_VACIOS, USUARIO_EXISTE, ERROR, CONTRASENAS_DIFERENTES }
    private final UsuarioDao usuarioDao;
    private final MutableLiveData<Resultado> resultado = new MutableLiveData<>();
    public RegistroViewModel(@NonNull Application application) {
        super(application);
        this.usuarioDao = AppDatabase.getDatabase(application).usuarioDao();
    }
    public LiveData<Resultado> getResultado() {
        return resultado;
    }
    public void registrar(String usr, String contrasena, String conf) {
        if (usr.isEmpty() || contrasena.isEmpty() || conf.isEmpty()) {
            resultado.setValue(Resultado.CAMPOS_VACIOS);
            return;
        }
        if (!contrasena.equals(conf)) {
            resultado.setValue(Resultado.CONTRASENAS_DIFERENTES);
        }
        AppDatabase.databaseWriteExecutor.execute(() -> {
            String usrNorm = usr.toLowerCase().trim();
            char[] psw = contrasena.toCharArray();
            String hash = PasswordUtils.generarHash(psw);
            try {
                if (usuarioDao.buscarPorUsuario(usrNorm) != null) {
                    resultado.postValue(Resultado.USUARIO_EXISTE);
                    return;
                }
                Usuario usuario = new Usuario(usrNorm, hash, "cliente");
                usuarioDao.registrarUsuario(usuario);
                resultado.postValue(Resultado.EXITO);
            } catch (Exception e) {
                resultado.postValue(Resultado.ERROR);
                Log.e("DATABASE ERROR", e.toString());
            }
        });
    }
}
