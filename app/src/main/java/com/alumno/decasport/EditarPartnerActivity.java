/**
 * Ficha de un partner para consultarlo, modificarlo o darlo de baja.
 * Se abre al pulsar un partner en la lista de partners.
 * Solo se pueden cambiar los partners dados de alta en la app que todavía no se han
 * enviado a la delegación: los que vienen de la API se volverían a poner como estaban
 * al sincronizar, y los ya enviados ya están en la sede.
 * Autor: Aimar (Reto 2)
 */
package com.alumno.decasport;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class EditarPartnerActivity extends AppCompatActivity {

    private AppDatabase db;
    // Partner que se está viendo (se carga de SQLite fuera de la pantalla)
    private Partner partner;

    private EditText edtNombre, edtNif, edtDireccion, edtTelefono, edtEmail;
    private TextView txtAviso, txtComercial;
    private Button btnGuardar, btnBaja;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar_partner);

        db = AppDatabase.getDatabase(this);

        edtNombre = findViewById(R.id.edtNombre);
        edtNif = findViewById(R.id.edtNif);
        edtDireccion = findViewById(R.id.edtDireccion);
        edtTelefono = findViewById(R.id.edtTelefono);
        edtEmail = findViewById(R.id.edtEmail);
        txtAviso = findViewById(R.id.txtAviso);
        txtComercial = findViewById(R.id.txtComercial);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnBaja = findViewById(R.id.btnBaja);

        btnGuardar.setOnClickListener(v -> guardarCambios());
        btnBaja.setOnClickListener(v -> confirmarBaja());
        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());

        // Al girar la pantalla los EditText ya conservan lo escrito: solo se rellenan la primera vez
        long id = getIntent().getLongExtra("partnerId", -1);
        cargarPartner(id, savedInstanceState == null);
    }

    private void cargarPartner(long id, boolean rellenarCampos) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Partner p = db.mantenimientoDao().partnerPorId(id);

            runOnUiThread(() -> {
                if (p == null) {
                    Toast.makeText(this, R.string.error_leer_datos, Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }
                partner = p;
                if (p.comercial != null) {
                    txtComercial.setText(getString(R.string.comercial) + " " + p.comercial);
                    txtComercial.setVisibility(View.VISIBLE);
                }
                if (rellenarCampos) {
                    edtNombre.setText(p.nombre);
                    edtNif.setText(p.nif);
                    edtDireccion.setText(p.direccion);
                    edtTelefono.setText(p.telefono);
                    edtEmail.setText(p.email);
                }
                if (p.idRemoto != null) {
                    soloConsulta(R.string.partner_de_sede);
                } else if (p.exportado) {
                    soloConsulta(R.string.partner_ya_enviado);
                }
            });
        });
    }

    // Deja la ficha solo para mirar: explica por qué y quita los botones de cambiar
    private void soloConsulta(int aviso) {
        txtAviso.setText(aviso);
        txtAviso.setVisibility(View.VISIBLE);
        for (EditText e : new EditText[]{edtNombre, edtNif, edtDireccion, edtTelefono, edtEmail}) {
            e.setEnabled(false);
        }
        btnGuardar.setVisibility(View.GONE);
        btnBaja.setVisibility(View.GONE);
    }

    private String valor(EditText e) {
        return e.getText().toString().trim();
    }

    private void guardarCambios() {
        if (partner == null) return;

        String nombre = valor(edtNombre);
        String nif = valor(edtNif);
        String direccion = valor(edtDireccion);
        String telefono = valor(edtTelefono);
        String email = valor(edtEmail);

        // Mismas comprobaciones que en el alta
        if (nombre.isEmpty() || nif.isEmpty() || direccion.isEmpty() || telefono.isEmpty()
                || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, R.string.gestion_validacion, Toast.LENGTH_LONG).show();
            return;
        }

        partner.nombre = nombre;
        partner.nif = nif;
        partner.direccion = direccion;
        partner.telefono = telefono;
        partner.email = email;

        AppDatabase.databaseWriteExecutor.execute(() -> {
            db.mantenimientoDao().actualizarPartner(partner);
            runOnUiThread(() -> {
                Toast.makeText(this, R.string.partner_modificado, Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    // Antes de borrar se pide confirmación
    private void confirmarBaja() {
        if (partner == null) return;

        new AlertDialog.Builder(this)
                .setTitle(R.string.dar_baja)
                .setMessage(getString(R.string.confirmar_baja_partner, partner.nombre))
                .setPositiveButton(android.R.string.ok, (dialog, which) -> darDeBaja())
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void darDeBaja() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            MantenimientoDao dao = db.mantenimientoDao();
            // Si tiene pedidos o visitas no se borra: se quedarían sin partner
            if (dao.contarPedidosDePartner(partner.id) > 0 || dao.contarVisitasDePartner(partner.id) > 0) {
                runOnUiThread(() ->
                        Toast.makeText(this, R.string.partner_con_datos, Toast.LENGTH_LONG).show());
                return;
            }
            dao.borrarPartner(partner);
            runOnUiThread(() -> {
                Toast.makeText(this, R.string.partner_dado_baja, Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }
}
