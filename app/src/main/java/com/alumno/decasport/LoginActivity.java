package com.alumno.decasport;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.alumno.decasport.seguridad.PasswordUtils;

/**
 * Actividad que gestiona el inicio de sesión de los usuarios
 * @author Unai
 * @version 1.1
 * @since 2026-12-02
 */
public class LoginActivity extends AppCompatActivity {

    private EditText textUsuario;
    private EditText textContrasena;
    protected AppDatabase db;

    /**
     * Carga la actividad, la base de datos SQLite y los elementos interactuables de la vista.
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down then this Bundle contains the data it most
     *     recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = AppDatabase.getDatabase(this);
        textUsuario = findViewById(R.id.usuario);
        textContrasena = findViewById(R.id.contrasena);
        Button buttonInicioSesion = findViewById(R.id.btnIniciarSesion);
        buttonInicioSesion.setOnClickListener(v -> iniciarSesion(
                conseguirTexto(textUsuario),
                conseguirTexto(textContrasena)
        ));
    }

    /**
     * Busca un usuario en la base de datos, recoge su contraseña asociada
     * y la compara con el hash almacenado en la base de datos para verificar el inicio de sesión.
     * Si la comparación devuelve {@code true}, lanza {@link #lanzarMenu(String, String)}, en caso de
     * {@code false} muestra un mensaje de error, borra los campos y establece el focus en {@link #textUsuario}.
     * @param usr Nombre de usuario introducido en {@link #textUsuario}.
     * @param pswInput Contraseña introducida en {@link #textContrasena}.
     */
    public void iniciarSesion(String usr, String pswInput) {

        if (usr.isEmpty() || pswInput.isEmpty()) {
            Toast.makeText(this, R.string.error_campos_vacios, Toast.LENGTH_SHORT).show();
            textContrasena.setText("");
            textUsuario.setText("");
            textUsuario.requestFocus();
            return;
        }

        AppDatabase.databaseWriteExecutor.execute(() -> {
            String usrNorm = usr.toLowerCase();
            String hash = db.usuarioDao().obtenerContrasena(usrNorm);
            char[] psw = pswInput.toCharArray();
            boolean ok = hash != null && PasswordUtils.verificarHash(psw, hash);

            runOnUiThread(() -> {
                if (!ok) {
                    Toast.makeText(this, R.string.error_credenciales, Toast.LENGTH_SHORT).show();
                    textContrasena.setText("");
                    textUsuario.setText("");
                    textUsuario.requestFocus();
                    return;
                }

                AppDatabase.databaseWriteExecutor.execute(() -> {
                    String rol = db.usuarioDao().obtenerRol(usrNorm);
                    runOnUiThread(() -> {
                        lanzarMenu(usr, rol);
                    });
                });
            });
        });

    }

    // Abre el menú y le pasa el nombre y el rol del usuario
    private void lanzarMenu(String usuario, String rol) {
        Intent i = new Intent(this, MenuActivity.class);
        i.putExtra("usuario", usuario);
        i.putExtra("rol", rol);
        startActivity(i);
        finish();
    }

    // Se ejecuta al pulsar "Crear cuenta"
    public void crearCuenta(View view) {
        Intent i = new Intent(this, RegistroActivity.class);
        startActivity(i);
        finish();
    }

    /**
     * Recoge el texto introducido en un {@code EditText}
     * @param texto {@code EditText} de donde se recogerá el texto
     * @return El texto contenido en el {@code EditText}
     */
    private String conseguirTexto(EditText texto) {
        return texto.getText().toString().trim();
    }
}
