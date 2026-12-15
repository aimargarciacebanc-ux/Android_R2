package com.alumno.decasport;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;
import androidx.room.Index;

@Entity(tableName = "detalle_pedido", foreignKeys = @ForeignKey(entity = Pedido.class,
        parentColumns = "id", childColumns = "pedidoId", onDelete = ForeignKey.CASCADE),
        indices = @Index("pedidoId"))
public class DetallePedido {
    @PrimaryKey(autoGenerate = true) public long id;
    public long pedidoId;
    public String codigoProducto, nombreProducto;
    public int cantidad;
    public long precioCentimos;
}
