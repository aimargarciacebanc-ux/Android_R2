package com.alumno.decasport;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.alumno.decasport.viewmodel.LoginViewModel;
import com.alumno.decasport.viewmodel.NavEvent;

/**
 * Actividad que gestiona el inicio de sesión de los usuarios
 * @author Unai
 * @version 1.1
 * @since 2026-12-02
 */
public class LoginActivity extends AppCompatActivity {

    private EditText etUsr, etPsw;
    private LoginViewModel viewModel;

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

        etUsr = findViewById(R.id.usuario);
        etPsw = findViewById(R.id.contrasena);

        Button btnLogin = findViewById(R.id.btnIniciarSesion);
        btnLogin.setOnClickListener(v -> viewModel.login(
                conseguirTexto(etUsr),
                conseguirTexto(etPsw)
        ));

        TextView teRegistro = findViewById(R.id.teRegistro);
        teRegistro.setOnClickListener(v -> viewModel.registro());

        viewModel = new ViewModelProvider(this).get(LoginViewModel.class);
        viewModel.getNavEvent().observe(this, navEvent -> {
            if (navEvent == null) return;
            viewModel.onNavigationHandled();
            if (navEvent instanceof NavEvent.IrAInicio) {
                NavEvent.IrAInicio e = (NavEvent.IrAInicio) navEvent;
                Intent i = new Intent(this, MenuActivity.class);
                i.putExtra("usuario", e.usr);
                i.putExtra("rol", e.rol);
                startActivity(i);
                finish();
            }
            if (navEvent instanceof NavEvent.IrARegistro) {
                Intent i = new Intent(this, RegistroActivity.class);
                startActivity(i);
                finish();
            }
        });
        viewModel.getResultado().observe(this, resultado -> {
            switch (resultado) {
                case CAMPOS_VACIOS:
                    Toast.makeText(this, R.string.error_campos_vacios, Toast.LENGTH_SHORT).show();
                    break;
                case NO_EXISTE:
                    Toast.makeText(this, R.string.usuario_no_existe, Toast.LENGTH_SHORT).show();
                    break;
                case CONTRASENA_INCORRECTA:
                    Toast.makeText(this, R.string.error_credenciales, Toast.LENGTH_SHORT).show();
                    break;
                case ERROR:
                    Toast.makeText(this, R.string.error_login, Toast.LENGTH_SHORT).show();
                    break;
            }
        });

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
