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
        int margen = (int)(16 * getResources().getDisplayMetrics().density);
        panel.setPadding(margen, margen, margen, margen);
        scroll.addView(panel);
        setContentView(scroll);
        TextView titulo = texto("partners".equals(modo) ? "Clientes / partners" : "historial".equals(modo) ? "Pedidos del día" : "Enviar a delegación");
        titulo.setTextSize(24);
        estado = texto("");
        if ("partners".equals(modo)) pantallaPartners();
        else if ("historial".equals(modo)) pantallaHistorial();
        else if ("exportar".equals(modo)) pantallaExportar();
        else { finish(); return; }
        boton("Volver", v -> finish());
    }
    private TextView texto(String s) { TextView t = new TextView(this); t.setText(s); panel.addView(t); return t; }
    private EditText campo(String hint, int tipo) { EditText e = new EditText(this); e.setHint(hint); e.setInputType(tipo); panel.addView(e); return e; }
    private Button boton(String s, View.OnClickListener l) { Button b = new Button(this); b.setText(s); b.setOnClickListener(l); panel.addView(b); return b; }
    private String valor(EditText e) { return e.getText().toString().trim(); }
    private void mensaje(String s) { estado.setText(s); }
    private interface Tarea { String ejecutar() throws Exception; }
    private void ejecutar(Tarea tarea, Runnable alTerminar) {
        if (ocupado) return;
        ocupado = true;
        mensaje("Procesando...");
        HILO.execute(() -> {
            try {
                String resultado = tarea.ejecutar();
                runOnUiThread(() -> { ocupado = false; if (isFinishing() || isDestroyed()) return; if (alTerminar != null) alTerminar.run(); mensaje(resultado); });
            } catch (Exception e) {
                runOnUiThread(() -> { ocupado = false; if (!isFinishing() && !isDestroyed()) mensaje("Error: " + e.getMessage()); });
            }
        });
    }
    private void pantallaPartners() {
        EditText nombre = campo("Nombre / razón social", 1), nif = campo("NIF", 1), direccion = campo("Dirección", 1), telefono = campo("Teléfono", 3), email = campo("Email", 33);
        TextView listado = texto("");
        boton("Guardar partner", v -> {
            Partner p = new Partner(); p.nombre = valor(nombre); p.nif = valor(nif); p.direccion = valor(direccion); p.telefono = valor(telefono); p.email = valor(email);
            if (p.nombre.isEmpty() || p.nif.isEmpty() || p.direccion.isEmpty() || p.telefono.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(p.email).matches()) { mensaje("Completa todos los campos con un email válido."); return; }
            p.fechaAlta = LocalDate.now().toString();
            ejecutar(() -> "Partner guardado: " + db.gestionDao().insertarPartner(p), () -> { for (EditText e : new EditText[]{nombre,nif,direccion,telefono,email}) e.setText(""); cargarPartners(listado); });
        });
        cargarPartners(listado);
    }
    private void cargarPartners(TextView listado) {
        HILO.execute(() -> {
            try { List<Partner> datos = db.gestionDao().partners(); StringBuilder b = new StringBuilder("Partners guardados: " + datos.size()); for (Partner p : datos) b.append("\n").append(p); runOnUiThread(() -> listado.setText(b.toString())); }
            catch (Exception e) { runOnUiThread(() -> mensaje("Error de lectura: " + e.getMessage())); }
        });
    }
    private void pantallaHistorial() {
        boton("Consultar pedidos del día", v -> consultarPedidos());
        consultarPedidos();
    }
    private void consultarPedidos() {
        ejecutar(() -> {
            List<Pedido> datos = db.gestionDao().pedidosDelDia(LocalDate.now().toString());
            StringBuilder b = new StringBuilder("Pedidos de hoy: " + datos.size());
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
        texto("Genera dos JSON: nuevos partners pendientes y todos los pedidos del día con sus detalles. Selecciona una carpeta de destino.");
        boton("Consultar datos pendientes", v -> ejecutar(() -> "Nuevos partners: " + db.gestionDao().nuevosPartners().size() + "\nPedidos de hoy: " + db.gestionDao().pedidosDelDia(LocalDate.now().toString()).size(), null));
        boton("Exportar JSON", v -> { if (!ocupado) { try { startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE), 100); } catch (Exception e) { mensaje("No hay selector de carpetas disponible."); } } });
    }
    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode,resultCode,data);
        if (requestCode == 100 && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) { Uri uri = data.getData(); ejecutar(() -> ExportadorJSON.exportar(getApplicationContext(),db,uri),null); }
    }
}
