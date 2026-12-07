package com.alumno.decasport;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.alumno.decasport.viewmodel.NavEvent;
import com.alumno.decasport.viewmodel.RegistroViewModel;

/**
 * Pantalla de registro de la aplicación.
 * <p>
 * Se encarga únicamente de la interfaz: lee los datos de los campos,
 * delega la lógica en {@link RegistroViewModel} y reacciona a los
 * resultados que este publica (mostrando mensajes, navegando a otra
 * pantalla, etc.).
 * <p>
 * Layout asociado: {@code R.layout.activity_registro}.
 *
 * @author Unai
 * @version 1.0
 * @see RegistroViewModel
 * @since 04-12-26
 */
public class RegistroActivity extends AppCompatActivity {

    private RegistroViewModel viewModel;
    private EditText etUsr, etPsw, etConf;

    /**
     * Inicializa la pantalla de registro.
     * <p>
     * Crea el layout, enlaza las vistas, obtiene el
     * {@link RegistroViewModel} y registra el observer y un listener
     * del botón que reaccionan al clic del botón y el resultado del registro.
     *
     * @param savedInstanceState Estado guardado de la Activity si se está
     *                           recreando (por ejemplo al rotar la pantalla),
     *                           o {@code null} si es la primera vez que se crea
     *                           la Activity.
     */
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        etUsr = findViewById(R.id.usuario);
        etPsw = findViewById(R.id.contrasena);
        etConf = findViewById(R.id.conf_contrasena);
        Button btnRegistro = findViewById(R.id.btnRegistrar);
        TextView teLogin = findViewById(R.id.teVolverALogin);

        viewModel = new ViewModelProvider(this).get(RegistroViewModel.class);
        viewModel.getNavEvent().observe(this, navEvent -> {
            if (navEvent == null) return;
            viewModel.onNavigationHandled();
            if (navEvent instanceof NavEvent.IrALogin) {
                lanzarLogin();
            }
        });
        viewModel.getResultado().observe(this, resultado -> {
            switch (resultado) {
                case EXITO:
                    Toast.makeText(this, "Usuario registrado correctamente", Toast.LENGTH_SHORT).show();
                    lanzarLogin();
                    break;
                case CAMPOS_VACIOS:
                    Toast.makeText(this, "Rellena todos los campos", Toast.LENGTH_SHORT).show();
                    break;
                case USUARIO_EXISTE:
                    Toast.makeText(this, "Usuario ya existe", Toast.LENGTH_SHORT).show();
                    break;
                case CONTRASENAS_DIFERENTES:
                    Toast.makeText(this, "Contraseñas introducidas son diferentes", Toast.LENGTH_SHORT).show();
                    break;
                case ERROR:
                    Toast.makeText(this, "Error al registrar usuario", Toast.LENGTH_SHORT).show();
                    break;
            }
        });

        btnRegistro.setOnClickListener(v -> viewModel.registrar(
                etUsr.getText().toString().trim(),
                etPsw.getText().toString().trim(),
                etConf.getText().toString().trim()
        ));
        teLogin.setOnClickListener(v -> viewModel.volverALogin());
    }

    /**
     * Abre la pantalla de inicio de sesión y cierra la actual.
     * <p>
     * Crea un {@link Intent} explícito hacia {@link LoginActivity}, lo lanza
     * con {@code startActivity} y llama a {@code finish()} para sacar la
     * Activity actual de la pila de pantallas.
     * <p>
     * Se invoca normalmente cuando el registro termina con éxito, desde el
     * observer que escucha el {@link RegistroViewModel.Resultado}.
     */
    private void lanzarLogin() {
        Intent i = new Intent(this, LoginActivity.class);
        startActivity(i);
        finish();
    }
}