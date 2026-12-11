package com.alumno.decasport;

import android.os.Bundle;
import android.view.View;
import android.widget.CalendarView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;

public class AgendaActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        setContentView(R.layout.activity_agenda);
        CalendarView calendario = findViewById(R.id.calendario);
        TextView fecha = findViewById(R.id.txtFecha);
        calendario.setOnDateChangeListener((view, year, month, day) -> {
            String seleccion = LocalDate.of(year, month + 1, day)
                    .format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM));
            fecha.setText(getString(R.string.fecha_seleccionada, seleccion));
        });
    }
    public void volver(View view) { finish(); }
}
