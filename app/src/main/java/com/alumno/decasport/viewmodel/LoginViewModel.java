package com.alumno.decasport.viewmodel;

import static com.alumno.decasport.seguridad.PasswordUtils.verificarHash;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.alumno.decasport.AppDatabase;
import com.alumno.decasport.DatosPrueba;
import com.alumno.decasport.UsuarioDao;


public class LoginViewModel extends AndroidViewModel {

    public enum Resultado { ERROR, CAMPOS_VACIOS, NO_EXISTE, CONTRASENA_INCORRECTA }
    private final UsuarioDao usuarioDao;
    private final MutableLiveData<Resultado> resultado = new MutableLiveData<>();
    private final MutableLiveData<NavEvent> navEvent = new MutableLiveData<>();

    /**
     * Devuelve el evento de navegación pendiente para que la Activity lo observe.
     * Solo expone lectura; la modificación se hace dentro del ViewModel.
     *
     * @return LiveData con el evento de navegación, o {@code null} si no hay ninguno pendiente.
     */
    public LiveData<NavEvent> getNavEvent() {
        return navEvent;
    }

    /**
     * Marca el evento de navegación como consumido.
     * La Activity debe llamarlo tras gestionar el evento para evitar que se repita
     * al rotar la pantalla. Debe invocarse desde el hilo principal.
     */
    public void onNavigationHandled() {
        navEvent.setValue(null);
    }

    /**
     * Crea el ViewModel e inicializa el acceso a la base de datos de usuarios.
     *
     * @param application contexto de la aplicación, usado para obtener la instancia de {@link AppDatabase}.
     */
    public LoginViewModel(@NonNull Application application) {
        super(application);
        usuarioDao = AppDatabase.getDatabase(application).usuarioDao();
    }

    /**
     * Devuelve el resultado del último intento de login para que la Activity lo observe.
     *
     * @return LiveData con el {@link Resultado} de la operación.
     */
    public LiveData<Resultado> getResultado() {
        return resultado;
    }

    /**
     * Inicia sesión en la aplicación después de validar los datos
     * del formulario.
     * <p>
     * El proceso se divide en dos fases:
     * <ol>
     *     <li><b>Validación rápida:</b> Comprueba que ningún
     *     campo esté vacío. Si falla, publica el resultado
     *     correspondiente y termina sin tocar la base de datos.</li>
     *     <li><b>Acceso a la base de datos:</b> Normaliza el
     *     nombre de usuario, comprueba que el usuario exista, y,
     *     que la contraseña introducida sea correcta. Si es correcto,
     *     se inicia {@link com.alumno.decasport.MenuActivity}.</li>
     * </ol>
     * <p>
     * El resultado no se devuelve directamente: se publica en el
     * {@link LiveData} que expone {@link #getResultado()}, y la Activity lo
     * recibe a través de su observer.
     * <p>
     * Posibles resultados publicados:
     * <ul>
     *     <li>{@code CAMPOS_VACIOS}: Alguno de los campos está vacío.</li>
     *     <li>{@code NO_EXISTE}: El usuario introducido no existe en la base de datos.</li>
     *     <li>{@code CONTRASENA_INCORRECTA}: La contraseña introducida no es correcta.</li>
     *     <li>{@code ERROR}: Ocurrió una excepción al acceder a la base de datos.</li>
     * </ul>
     * @param usr Nombre de usuario escrito en el formulario. Se guarda
     *            normalizado (minúsculas y sin espacios en los extremos).
     * @param contrasena Contraseña en texto plano.
     */
    public void login(String usr, String contrasena) {
        if (usr.isEmpty() || contrasena.isEmpty()) {
            resultado.setValue(Resultado.CAMPOS_VACIOS);
            return;
        }

        AppDatabase.databaseWriteExecutor.execute(() -> {
            DatosPrueba.cargarAdminSiFalta(usuarioDao);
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

    /**
     * Solicita la navegación a la pantalla de registro.
     * Emite el evento {@link NavEvent.IrARegistro} para que la Activity lo gestione.
     * Debe invocarse desde el hilo principal.
     */
    public void registro() { navEvent.setValue(new NavEvent.IrARegistro()); }
}