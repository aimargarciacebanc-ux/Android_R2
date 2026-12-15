package com.alumno.decasport;

import androidx.room.*;
import java.util.List;

@Dao
public abstract class GestionDao {
    @Insert public abstract long insertarPartner(Partner partner);
    @Insert public abstract long insertarPedido(Pedido pedido);
    @Insert public abstract void insertarDetalles(List<DetallePedido> detalles);
    @Query("SELECT * FROM partners ORDER BY nombre") public abstract List<Partner> partners();
    @Query("SELECT * FROM partners WHERE exportado = 0 ORDER BY id") public abstract List<Partner> nuevosPartners();
    @Query("SELECT * FROM pedidos WHERE fecha = :fecha ORDER BY id") public abstract List<Pedido> pedidosDelDia(String fecha);
    @Query("SELECT * FROM detalle_pedido WHERE pedidoId = :id ORDER BY id") public abstract List<DetallePedido> detalles(long id);
    @Query("UPDATE partners SET exportado = 1 WHERE id IN (:ids)") public abstract void marcarExportados(List<Long> ids);
    @Query("SELECT COUNT(*) FROM pedidos") public abstract int contarPedidos();
    @Insert public abstract long insertarVisita(Visita visita);
    @Query("SELECT v.fecha, v.hora, v.motivo, v.comercial, p.nombre AS partner FROM visitas v JOIN partners p ON p.id = v.partnerId WHERE v.comercial = :comercial AND v.fecha >= :desde ORDER BY v.fecha, v.hora")
    public abstract List<VisitaConPartner> visitasDesde(String comercial, String desde);
    @Query("SELECT COUNT(*) FROM visitas WHERE comercial = :comercial AND fecha = :fecha AND hora = :hora")
    public abstract int visitasEnHorario(String comercial, String fecha, String hora);
    @Transaction public long guardarPedido(Pedido pedido, List<DetallePedido> detalles) {
        if (detalles.isEmpty()) throw new IllegalArgumentException("Pedido sin productos");
        long total = 0;
        for (DetallePedido d : detalles) {
            if (d.cantidad <= 0 || d.precioCentimos < 0) throw new IllegalArgumentException("Detalle incorrecto");
            total = Math.addExact(total, Math.multiplyExact(d.precioCentimos, (long)d.cantidad));
        }
        pedido.totalCentimos = total;
        long id = insertarPedido(pedido);
        for (DetallePedido d : detalles) d.pedidoId = id;
        insertarDetalles(detalles);
        return id;
    }
}
