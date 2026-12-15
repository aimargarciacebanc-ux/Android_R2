package com.alumno.decasport;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.List;
import java.util.Locale;

// Agenda del comercial: consulta sus visitas programadas y registra nuevas en SQLite
public class AgendaActivity extends AppCompatActivity {
    private AppDatabase db;
    private String comercial;
    private LocalDate fecha = LocalDate.now();
    private String hora;
    private boolean guardando;
    private Spinner partners;
    private EditText motivo;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        setContentView(R.layout.activity_agenda);
        db = AppDatabase.getDatabase(this);
        comercial = getIntent().getStringExtra("usuario");
        if (comercial == null) { finish(); return; }
        partners = findViewById(R.id.spinnerPartner);
        motivo = findViewById(R.id.editMotivo);
        if (saved != null) {
            fecha = LocalDate.parse(saved.getString("fecha"));
            hora = saved.getString("hora");
        }

        CalendarView calendario = findViewById(R.id.calendario);
        calendario.setDate(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli());
        calendario.setOnDateChangeListener((view, year, month, day) -> {
            fecha = LocalDate.of(year, month + 1, day);
            mostrarFecha();
            cargarVisitas();
        });
        mostrarFecha();
        if (hora != null) ((Button) findViewById(R.id.btnHora)).setText(getString(R.string.agenda_hora_elegida, hora));
        cargarPartners();
        cargarVisitas();
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString("fecha", fecha.toString());
        out.putString("hora", hora);
    }

    private String formatear(LocalDate dia) {
        return dia.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM));
    }

    private void mostrarFecha() {
        ((TextView) findViewById(R.id.txtFecha)).setText(getString(R.string.fecha_seleccionada, formatear(fecha)));
    }

    private void cargarPartners() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                List<Partner> datos = db.gestionDao().partners();
                runOnUiThread(() -> {
                    ArrayAdapter<Partner> adaptador = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, datos);
                    adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    partners.setAdapter(adaptador);
                    if (datos.isEmpty()) avisar(R.string.sin_partners);
                });
            } catch (Exception e) {
                runOnUiThread(() -> avisar(R.string.error_leer_datos));
            }
        });
    }

    // Una sola consulta: las visitas desde hoy (o desde el día elegido, si es anterior)
    private void cargarVisitas() {
        LocalDate dia = fecha, hoy = LocalDate.now();
        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                List<VisitaConPartner> datos = db.gestionDao()
                        .visitasDesde(comercial, (dia.isBefore(hoy) ? dia : hoy).toString());
                StringBuilder delDia = new StringBuilder(), proximas = new StringBuilder();
                for (VisitaConPartner v : datos) {
                    String linea = v.hora + " · " + v.partner + " · " + v.motivo + "\n";
                    if (v.fecha.equals(dia.toString())) delDia.append(linea);
                    if (v.fecha.compareTo(hoy.toString()) >= 0)
                        proximas.append(formatear(LocalDate.parse(v.fecha))).append(' ').append(linea);
                }
                runOnUiThread(() -> {
                    // Si el usuario ya ha elegido otro día, esta respuesta llega tarde
                    if (!dia.equals(fecha)) return;
                    pintar(R.id.txtVisitasDia, delDia);
                    pintar(R.id.txtProximas, proximas);
                });
            } catch (Exception e) {
                runOnUiThread(() -> avisar(R.string.error_leer_datos));
            }
        });
    }

    private void pintar(int id, StringBuilder texto) {
        ((TextView) findViewById(id)).setText(texto.length() == 0 ? getString(R.string.agenda_sin_visitas) : texto.toString().trim());
    }

    public void elegirHora(View view) {
        new TimePickerDialog(this, (picker, h, m) -> {
            hora = String.format(Locale.ROOT, "%02d:%02d", h, m);
            ((Button) view).setText(getString(R.string.agenda_hora_elegida, hora));
        }, 9, 0, true).show();
    }

    public void guardarVisita(View view) {
        Partner partner = (Partner) partners.getSelectedItem();
        String texto = motivo.getText().toString().trim();
        if (partner == null) { avisar(R.string.sin_partners); return; }
        if (fecha.isBefore(LocalDate.now())) { avisar(R.string.agenda_fecha_pasada); return; }
        if (hora == null) { avisar(R.string.agenda_falta_hora); return; }
        if (texto.isEmpty()) { motivo.setError(getString(R.string.agenda_falta_motivo)); return; }
        if (guardando) return;
        guardando = true;

        Visita visita = new Visita();
        visita.partnerId = partner.id;
        visita.comercial = comercial;
        visita.fecha = fecha.toString();
        visita.hora = hora;
        visita.motivo = texto;

        AppDatabase.databaseWriteExecutor.execute(() -> {
            int resultado;
            try {
                if (db.gestionDao().visitasEnHorario(comercial, visita.fecha, visita.hora) > 0) {
                    resultado = R.string.agenda_hora_ocupada;
                } else {
                    db.gestionDao().insertarVisita(visita);
                    resultado = R.string.agenda_guardada;
                }
            } catch (Exception e) {
                resultado = R.string.agenda_error_guardar;
            }
            int mensaje = resultado;
            runOnUiThread(() -> {
                guardando = false;
                avisar(mensaje);
                if (mensaje == R.string.agenda_guardada) {
                    motivo.setText("");
                    cargarVisitas();
                }
            });
        });
    }

    private void avisar(int mensaje) { Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show(); }

    public void volver(View view) { finish(); }
}
