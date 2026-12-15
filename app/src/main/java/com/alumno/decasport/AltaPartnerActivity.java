package com.alumno.decasport;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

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

        findViewById(R.id.btnGuardarPartner).setOnClickListener(v ->
                vm.guardarPartner(valor(nombre), valor(nif), valor(direccion),
                        valor(telefono), valor(email)));

        volver.setOnClickListener(v -> finish());

        vm.getListadoPartners().observe(this, listado::setText);
        vm.getPartnerGuardado().observe(this, guardado -> {
            if (guardado == null || !guardado) return;
            for (EditText e : new EditText[]{nombre, nif, direccion, telefono, email}) {
                e.setText("");
            }
            vm.consumirPartnerGuardado();
        });
    }

    private String valor(EditText e) {
        return e.getText().toString().trim();
    }
}