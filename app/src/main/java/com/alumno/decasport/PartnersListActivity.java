package com.alumno.decasport;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alumno.decasport.viewmodel.PartnerRepository;
import com.alumno.decasport.viewmodel.PartnersViewModel;

public class PartnersListActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_partners_list);

        RecyclerView rv = findViewById(R.id.rvPartners);
        TextView tvVacio = findViewById(R.id.tvVacio);
        PartnerAdapter adapter = new PartnerAdapter();
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        // Al pulsar un partner se abre su ficha para modificarlo o darlo de baja
        adapter.setOnPartnerPulsado(p -> {
            Intent i = new Intent(this, EditarPartnerActivity.class);
            i.putExtra("partnerId", p.id);
            startActivity(i);
        });

        // Cambia AppDatabase.getInstance(...) por cómo obtienes tu base de datos
        AppDatabase.getDatabase(this).partnerDao().observarTodos()
                .observe(this, partners -> {
                    adapter.submitList(partners);
                    tvVacio.setVisibility(partners.isEmpty() ? View.VISIBLE : View.GONE);
                });

        findViewById(R.id.btnNuevoPartner).setOnClickListener(v ->
                // Cambia PartnerFormActivity por el nombre de tu Activity del formulario
                startActivity(new Intent(this, AltaPartnerActivity.class)));

        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());

        PartnersViewModel vm = new ViewModelProvider(this).get(PartnersViewModel.class);

        vm.partners.observe(this, partners -> {
            adapter.submitList(partners);
            tvVacio.setVisibility(partners.isEmpty() ? View.VISIBLE : View.GONE);
        });

        if (savedInstanceState == null) {     // evita repetir el aviso al girar la pantalla
            vm.getEstado().observe(this, estado -> {
                if (estado == PartnerRepository.Estado.SIN_CONEXION) {
                    Toast.makeText(this, "Sin conexión: se usa la copia local",
                            Toast.LENGTH_LONG).show();
                } else if (estado == PartnerRepository.Estado.ERROR) {
                    Toast.makeText(this, "Error al descargar los partners",
                            Toast.LENGTH_LONG).show();
                }
            });
        }
    }
}