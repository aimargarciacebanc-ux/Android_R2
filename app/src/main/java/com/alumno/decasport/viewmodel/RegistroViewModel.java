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

/**
 * ViewModel de la pantalla de {@link com.alumno.decasport.RegistroActivity}.
 * <p>
 * Contiene la lógica de registro y mantiene el estado de la interfaz,
 * de modo que sobrevive a cambios de configuración como la rotación de pantalla.
 * <p>
 * Extiende {@link androidx.lifecycle.AndroidViewModel} para disponer del
 * contexto de la aplicación (necesario para obtener {@link AppDatabase})
 * sin guardar referencias a ninguna Activity.
 * <p>
 * La Activity no llama a este ViewModel con {@code new}: lo obtiene con
 * {@code new ViewModelProvider(this).get(RegistroViewModel.class)} y
 * observa los {@link androidx.lifecycle.LiveData} que expone.
 *
 * @author Unai
 * @version 1.0
 * @see com.alumno.decasport.RegistroActivity
 * @see UsuarioDao
 * @since 04-12-2026
 */
public class RegistroViewModel extends AndroidViewModel {
    public enum Resultado { EXITO, CAMPOS_VACIOS, USUARIO_EXISTE, ERROR, CONTRASENAS_DIFERENTES }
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
     * Constructor del ViewModel de registro.
     * <p>
     * Android lo invoca automáticamente a través de {@code ViewModelProvider}
     * cuando la Activity pide el ViewModel por primera vez; no se llama a mano
     * con {@code new}. Al ser un {@link androidx.lifecycle.AndroidViewModel},
     * recibe el contexto de la aplicación en lugar del de una Activity.
     * <p>
     * Su función es dejar preparado el acceso a la base de datos: obtiene la
     * instancia única de {@link AppDatabase} y guarda el {@code UsuarioDao} para
     * que los demás métodos del ViewModel (como {@code registrar}) puedan
     * consultar e insertar usuarios.
     *
     * @param application Contexto global de la aplicación. Se usa para obtener
     *                    la base de datos y, a diferencia de una Activity,
     *                    no provoca fugas de memoria al sobrevivir a rotaciones
     *                    de pantalla.
     */
    public RegistroViewModel(@NonNull Application application) {
        super(application);
        this.usuarioDao = AppDatabase.getDatabase(application).usuarioDao();
    }

    /**
     * Devuelve el resultado del último intento de registro como un
     * {@link LiveData} de solo lectura.
     * <p>
     * Recibe una notificación cada vez que el ViewModel publica un nuevo
     * {@link Resultado} (por ejemplo {@code EXITO} o {@code USUARIO_EXISTE}).
     * Así la interfaz reacciona al resultado sin que el ViewModel tenga que
     * conocer la Activity.
     * <p>
     *
     * @return un {@code LiveData} que emite el {@link Resultado} de la
     *         operación de registro. Su valor es {@code null} hasta que se
     *         realiza el primer intento de registro.
     */
    public LiveData<Resultado> getResultado() {
        return resultado;
    }

    /**
     * Registra un nuevo usuario en la base de datos tras validar los datos
     * introducidos en el formulario.
     * <p>
     * El proceso se divide en dos fases:
     * <ol>
     *   <li><b>Validaciones rápidas:</b> comprueba que ningún
     *       campo esté vacío y que la contraseña y su confirmación coincidan.
     *       Si falla alguna, publica el resultado correspondiente y termina
     *       sin tocar la base de datos.</li>
     *   <li><b>Acceso a la base de datos:</b> normaliza el
     *       nombre de usuario, genera el hash de la contraseña, comprueba que
     *       el usuario no exista ya y, si todo es correcto, lo inserta con el
     *       rol {@code "cliente"}.</li>
     * </ol>
     * <p>
     * El resultado no se devuelve directamente: se publica en el
     * {@link LiveData} que expone {@link #getResultado()}, y la Activity lo
     * recibe a través de su observer.
     * <p>
     * Posibles resultados publicados:
     * <ul>
     *   <li>{@code CAMPOS_VACIOS}: alguno de los tres campos está vacío.</li>
     *   <li>{@code CONTRASENAS_DIFERENTES}: {@code contrasena} y {@code conf}
     *       no son iguales.</li>
     *   <li>{@code USUARIO_EXISTE}: ya hay un usuario con ese nombre.</li>
     *   <li>{@code EXITO}: el usuario se registró correctamente.</li>
     *   <li>{@code ERROR}: ocurrió una excepción al acceder a la base de datos.</li>
     * </ul>
     *
     * @param usr        nombre de usuario escrito en el formulario. Se guarda
     *                   normalizado (minúsculas y sin espacios en los extremos).
     * @param contrasena contraseña en texto plano. Nunca se guarda tal cual,
     *                   solo su hash.
     * @param conf       confirmación de la contraseña; debe ser idéntica a
     *                   {@code contrasena}.
     */
    public void registrar(String usr, String contrasena, String conf) {
        if (usr.isEmpty() || contrasena.isEmpty() || conf.isEmpty()) {
            resultado.setValue(Resultado.CAMPOS_VACIOS);
            return;
        }
        if (!contrasena.equals(conf)) {
            resultado.setValue(Resultado.CONTRASENAS_DIFERENTES);
            return;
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

    public void volverALogin() { navEvent.setValue(new NavEvent.IrALogin()); }
}
