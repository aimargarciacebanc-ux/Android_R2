package com.alumno.decasport;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "visitas", foreignKeys = @ForeignKey(entity = Partner.class,
        parentColumns = "id", childColumns = "partnerId"), indices = @Index("partnerId"))
public class Visita {
    @PrimaryKey(autoGenerate = true) public long id;
    public long partnerId;
    // fecha yyyy-MM-dd y hora HH:mm, así el orden alfabético es el cronológico
    public String comercial, fecha, hora, motivo;
}
