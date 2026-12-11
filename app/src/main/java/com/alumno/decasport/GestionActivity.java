package com.alumno.decasport;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.net.Uri;
import android.widget.*;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GestionActivity extends AppCompatActivity {
    private static final ExecutorService HILO = Executors.newSingleThreadExecutor();
    private AppDatabase db;
    private LinearLayout panel;
    private TextView estado;
    private boolean ocupado;
    private String modo;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        db = AppDatabase.getDatabase(this);
        modo = getIntent().getStringExtra("modo");
        ScrollView scroll = new ScrollView(this);
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        int margen = getResources().getDimensionPixelSize(R.dimen.margen_normal);
        panel.setPadding(margen, margen, margen, margen);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(androidx.core.content.ContextCompat.getColor(this, R.color.fondo_gris));
        scroll.addView(panel);
        setContentView(scroll);
        TextView titulo = texto("partners".equals(modo) ? getString(R.string.gestion_partners) : "historial".equals(modo) ? getString(R.string.gestion_historial) : getString(R.string.gestion_exportar));
        titulo.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.texto_titulo));
        titulo.setTextColor(androidx.core.content.ContextCompat.getColor(this, R.color.texto_oscuro));
        titulo.setTypeface(null, android.graphics.Typeface.BOLD);
        estado = texto("");
        if ("partners".equals(modo)) pantallaPartners();
        else if ("historial".equals(modo)) pantallaHistorial();
        else if ("exportar".equals(modo)) pantallaExportar();
        else { finish(); return; }
        boton(getString(R.string.volver), v -> finish());
    }
    private TextView texto(String s) { TextView t = new TextView(this); t.setText(s); panel.addView(t); return t; }
    private EditText campo(String hint, int tipo) { EditText e = new EditText(this); e.setHint(hint); e.setInputType(tipo); e.setSingleLine(true); panel.addView(e); return e; }
    private Button boton(String s, View.OnClickListener l) { androidx.appcompat.widget.AppCompatButton b = new androidx.appcompat.widget.AppCompatButton(this); b.setBackgroundResource(R.drawable.fondo_boton); b.setSupportBackgroundTintList(null); b.setTextColor(androidx.core.content.ContextCompat.getColor(this, R.color.blanco)); b.setAllCaps(false); b.setText(s); b.setOnClickListener(l); LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.topMargin = getResources().getDimensionPixelSize(R.dimen.margen_pequeno); b.setMinHeight(getResources().getDimensionPixelSize(R.dimen.altura_boton)); panel.addView(b, lp); return b; }
    private String valor(EditText e) { return e.getText().toString().trim(); }
    private void mensaje(String s) { estado.setText(s); }
    private interface Tarea { String ejecutar() throws Exception; }
    private void ejecutar(Tarea tarea, Runnable alTerminar) {
        if (ocupado) return;
        ocupado = true;
        mensaje(getString(R.string.procesando));
        HILO.execute(() -> {
            try {
                String resultado = tarea.ejecutar();
                runOnUiThread(() -> { ocupado = false; if (isFinishing() || isDestroyed()) return; if (alTerminar != null) alTerminar.run(); mensaje(resultado); });
            } catch (Exception e) {
                runOnUiThread(() -> { ocupado = false; if (!isFinishing() && !isDestroyed()) mensaje(getString(R.string.gestion_error, e.getMessage())); });
            }
        });
    }
    private void pantallaPartners() {
        EditText nombre = campo(getString(R.string.gestion_nombre), 1), nif = campo(getString(R.string.gestion_nif), 1), direccion = campo(getString(R.string.gestion_direccion), 1), telefono = campo(getString(R.string.gestion_telefono), 3), email = campo(getString(R.string.gestion_email), 33);
        TextView listado = texto("");
        boton(getString(R.string.guardar_partner), v -> {
            Partner p = new Partner(); p.nombre = valor(nombre); p.nif = valor(nif); p.direccion = valor(direccion); p.telefono = valor(telefono); p.email = valor(email);
            if (p.nombre.isEmpty() || p.nif.isEmpty() || p.direccion.isEmpty() || p.telefono.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(p.email).matches()) { mensaje(getString(R.string.gestion_validacion)); return; }
            p.fechaAlta = LocalDate.now().toString();
            ejecutar(() -> getString(R.string.gestion_guardado, db.gestionDao().insertarPartner(p)), () -> { for (EditText e : new EditText[]{nombre,nif,direccion,telefono,email}) e.setText(""); cargarPartners(listado); });
        });
        cargarPartners(listado);
    }
    private void cargarPartners(TextView listado) {
        HILO.execute(() -> {
            try { List<Partner> datos = db.gestionDao().partners(); StringBuilder b = new StringBuilder(getString(R.string.gestion_total_partners, datos.size())); for (Partner p : datos) b.append("\n").append(p); runOnUiThread(() -> listado.setText(b.toString())); }
            catch (Exception e) { runOnUiThread(() -> mensaje(getString(R.string.gestion_error_lectura, e.getMessage()))); }
        });
    }
    private void pantallaHistorial() {
        boton(getString(R.string.gestion_consultar), v -> consultarPedidos());
        consultarPedidos();
    }
    private void consultarPedidos() {
        ejecutar(() -> {
            List<Pedido> datos = db.gestionDao().pedidosDelDia(LocalDate.now().toString());
            StringBuilder b = new StringBuilder(getString(R.string.gestion_total_pedidos, datos.size()));
            for (Pedido p : datos) {
                b.append("\nPedido ").append(p.id).append(" | Partner ").append(p.partnerId)
                        .append(" | ").append(String.format(java.util.Locale.getDefault(), "%.2f €", p.totalCentimos / 100.0));
                for (DetallePedido d : db.gestionDao().detalles(p.id))
                    b.append("\n  ").append(d.nombreProducto).append(" x ").append(d.cantidad);
            }
            return b.toString();
        }, null);
    }
    private void pantallaExportar() {
        texto(getString(R.string.gestion_instrucciones));
        boton(getString(R.string.gestion_pendientes), v -> ejecutar(() -> getString(R.string.gestion_nuevos, db.gestionDao().nuevosPartners().size()) + "\n" + getString(R.string.gestion_total_pedidos, db.gestionDao().pedidosDelDia(LocalDate.now().toString()).size()), null));
        boton(getString(R.string.gestion_json), v -> { if (!ocupado) { try { startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE), 100); } catch (Exception e) { mensaje(getString(R.string.gestion_sin_selector)); } } });
    }
    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode,resultCode,data);
        if (requestCode == 100 && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) { Uri uri = data.getData(); ejecutar(() -> ExportadorJSON.exportar(getApplicationContext(),db,uri).mensaje,null); }
    }
}