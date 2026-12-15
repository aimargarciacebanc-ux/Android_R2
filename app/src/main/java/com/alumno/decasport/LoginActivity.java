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
 * Pantalla de login de la aplicación.
 * <p>
 * Se encarga únicamente de la interfaz: lee los datos de los campos,
 * delega la lógica en {@link LoginViewModel} y reacciona a los
 * resultados que este publica (mostrando mensajes, navegando a otra
 * pantalla, etc.).
 * <p>
 * Layout asociado: {@code R.layout.activity_login}.
 *
 * @author Unai
 * @version 1.1
 * @see LoginViewModel
 * @see NavEvent
 * @since 04-12-26
 */
public class LoginActivity extends AppCompatActivity {

    private EditText etUsr, etPsw;
    private LoginViewModel viewModel;

    /**
     * Inicializa la pantalla de login.
     * <p>
     * Crea el layout, enlaza las vistas, obtiene el
     * {@link LoginViewModel} y registra los observer y los listener
     * del botón y etiqueta que reaccionan al clic del ratón y el resultado del registro.
     *
     * @param savedInstanceState Estado guardado de la Activity si se está
     *                           recreando (por ejemplo al rotar la pantalla),
     *                           o {@code null} si es la primera vez que se crea
     *                           la Activity.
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
                // Después del login va la pantalla de presentación, y desde ella se entra al menú
                Intent i = new Intent(this, AcercaDeActivity.class);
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
