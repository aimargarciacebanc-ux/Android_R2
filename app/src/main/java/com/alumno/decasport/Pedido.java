package com.alumno.decasport;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;
import androidx.room.Index;

@Entity(tableName = "pedidos", foreignKeys = @ForeignKey(entity = Partner.class,
        parentColumns = "id", childColumns = "partnerId"), indices = @Index("partnerId"))
public class Pedido {
    @PrimaryKey(autoGenerate = true) public long id;
    public long partnerId;
    public String fecha;
    public long totalCentimos;
}
