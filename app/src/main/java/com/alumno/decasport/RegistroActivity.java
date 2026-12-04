package com.alumno.decasport;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.alumno.decasport.viewmodel.RegistroViewModel;

public class RegistroActivity extends AppCompatActivity {

    private RegistroViewModel viewModel;
    private EditText etUsr, etPsw, etConf;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        etUsr = findViewById(R.id.usuario);
        etPsw = findViewById(R.id.contrasena);
        etConf = findViewById(R.id.conf_contrasena);
        Button btnRegistro = findViewById(R.id.btnRegistrar);

        viewModel = new ViewModelProvider(this).get(RegistroViewModel.class);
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

        btnRegistro.setOnClickListener(v -> {
            viewModel.registrar(
                    etUsr.getText().toString().trim(),
                    etPsw.getText().toString().trim(),
                    etConf.getText().toString().trim()
            );
        });
    }
    private void lanzarLogin() {
        Intent i = new Intent(this, LoginActivity.class);
        startActivity(i);
        finish();
    }
}