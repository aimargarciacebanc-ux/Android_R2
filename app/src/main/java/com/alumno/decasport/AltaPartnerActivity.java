package com.alumno.decasport;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.alumno.decasport.viewmodel.AltaPartnerViewModel;

public class AltaPartnerActivity extends AppCompatActivity {

    private AltaPartnerViewModel vm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_partners);

        vm = new ViewModelProvider(this).get(AltaPartnerViewModel.class);

        EditText nombre = findViewById(R.id.edtNombre);
        EditText nif = findViewById(R.id.edtNif);
        EditText direccion = findViewById(R.id.edtDireccion);
        EditText telefono = findViewById(R.id.edtTelefono);
        EditText email = findViewById(R.id.edtEmail);
        TextView listado = findViewById(R.id.txtListadoPartners);
        Button volver = findViewById(R.id.btnVolver);

        // El partner queda asociado al comercial que ha iniciado sesión
        String comercial = getIntent().getStringExtra("usuario");
        TextView txtComercial = findViewById(R.id.txtComercial);
        txtComercial.setText(getString(R.string.comercial) + " " + comercial);

        findViewById(R.id.btnGuardarPartner).setOnClickListener(v -> {
            boolean correcto = vm.guardarPartner(valor(nombre), valor(nif), valor(direccion),
                    valor(telefono), valor(email), comercial);
            if (!correcto) {
                Toast.makeText(this, R.string.gestion_validacion, Toast.LENGTH_LONG).show();
            }
        });

        volver.setOnClickListener(v -> finish());

        vm.getListadoPartners().observe(this, listado::setText);
        // Al guardar: se vacía el formulario y se enseña el email de bienvenida simulado
        vm.getPartnerGuardado().observe(this, partner -> {
            if (partner == null) return;
            vm.consumirPartnerGuardado();
            for (EditText e : new EditText[]{nombre, nif, direccion, telefono, email}) {
                e.setText("");
            }
            EmailSimulado.mostrar(this, partner, () -> { });
        });
    }

    private String valor(EditText e) {
        return e.getText().toString().trim();
    }
}