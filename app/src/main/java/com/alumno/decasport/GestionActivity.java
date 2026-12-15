package com.alumno.decasport;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.alumno.decasport.viewmodel.GestionViewModel;

/** Conecta el layout activity_gestion.xml con GestionViewModel según el "modo" recibido. */
public class GestionActivity extends AppCompatActivity {
    private GestionViewModel vm;

    private final ActivityResultLauncher<Uri> selectorCarpeta =
            registerForActivityResult(new ActivityResultContracts.OpenDocumentTree(), uri -> {
                if (uri != null) vm.exportarJson(uri);
            });

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);

        String modo = getIntent().getStringExtra("modo");
        if (modo == null) modo = "";
        int titulo;
        switch (modo) {
            case "partners":  titulo = R.string.gestion_partners;  break;
            case "historial": titulo = R.string.gestion_historial; break;
            case "exportar":  titulo = R.string.gestion_exportar;  break;
            default: finish(); return;
        }

        setContentView(R.layout.activity_gestion);
        vm = new ViewModelProvider(this).get(GestionViewModel.class);

        ((TextView) findViewById(R.id.txtTitulo)).setText(titulo);
        TextView estado = findViewById(R.id.txtEstado);
        vm.getEstado().observe(this, estado::setText);
        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());

        boolean primeraVez = saved == null; // en rotaciones el ViewModel ya tiene los datos
        switch (modo) {
            case "partners":
                // Se pasa el comercial para asociarlo a los partners que dé de alta
                Intent lista = new Intent(this, PartnersListActivity.class);
                lista.putExtra("usuario", getIntent().getStringExtra("usuario"));
                startActivity(lista);
                finish();
                break;
            case "historial": pantallaHistorial(primeraVez); break;
            default:          pantallaExportar();            break;
        }
    }

    private String valor(EditText e) { return e.getText().toString().trim(); }

    private void pantallaHistorial(boolean primeraVez) {
        findViewById(R.id.seccionHistorial).setVisibility(View.VISIBLE);
        findViewById(R.id.btnConsultar).setOnClickListener(v -> vm.consultarPedidos());
        if (primeraVez) vm.consultarPedidos();
    }

    private void pantallaExportar() {
        findViewById(R.id.seccionExportar).setVisibility(View.VISIBLE);
        findViewById(R.id.btnPendientes).setOnClickListener(v -> vm.consultarPendientes());
        findViewById(R.id.btnExportarJson).setOnClickListener(v -> {
            try { selectorCarpeta.launch(null); }
            catch (Exception e) { vm.avisarSinSelector(); }
        });
    }
}