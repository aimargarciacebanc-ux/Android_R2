package com.alumno.decasport;

import android.content.Intent;
import android.os.Bundle;
import android.telecom.Call;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.alumno.decasport.seguridad.PasswordUtils;

public class LoginActivity extends AppCompatActivity {

    private EditText textUsuario;
    private EditText textContrasena;
    protected AppDatabase db;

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

    // Se ejecuta al pulsar "Iniciar sesión" (android:onClick en el layout)
    public void iniciarSesion(String usr, String pswInput) {

        if (usr.isEmpty() || pswInput.isEmpty()) {
            Toast.makeText(this, R.string.error_campos_vacios, Toast.LENGTH_SHORT).show();
            textContrasena.setText("");
            textUsuario.setText("");
            textUsuario.requestFocus();
            return;
        }
        AppDatabase.databaseWriteExecutor.execute(() -> {
            String hash = db.usuarioDao().obtenerContrasena(usr);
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
                    String rol = db.usuarioDao().obtenerRol(usr);
                    lanzarMenu(usr, rol);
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
        Toast.makeText(this, R.string.crear_cuenta_proximamente, Toast.LENGTH_SHORT).show();
    }
    private String conseguirTexto(EditText texto) {
        return texto.getText().toString().trim();
    }
}
