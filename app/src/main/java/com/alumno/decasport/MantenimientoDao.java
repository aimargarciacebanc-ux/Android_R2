/**
 * Consultas para modificar y dar de baja partners y pedidos.
 * Autor: Aimar (Reto 2)
 */
package com.alumno.decasport;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import java.util.List;

@Dao
public abstract class MantenimientoDao {

    // ---- Partners ----

    @Query("SELECT * FROM partners WHERE id = :id")
    public abstract Partner partnerPorId(long id);

    @Update
    public abstract void actualizarPartner(Partner partner);

    @Delete
    public abstract void borrarPartner(Partner partner);

    // Para no borrar un partner que ya tiene pedidos o visitas
    @Query("SELECT COUNT(*) FROM pedidos WHERE partnerId = :id")
    public abstract int contarPedidosDePartner(long id);

    @Query("SELECT COUNT(*) FROM visitas WHERE partnerId = :id")
    public abstract int contarVisitasDePartner(long id);

    // ---- Pedidos ----

    // Todos los pedidos con el nombre de su partner, los más nuevos primero
    @Query("SELECT p.id, p.fecha, p.totalCentimos, pa.nombre AS partner FROM pedidos p "
            + "JOIN partners pa ON pa.id = p.partnerId ORDER BY p.fecha DESC, p.id DESC")
    public abstract List<PedidoConPartner> pedidos();

    @Query("SELECT p.id, p.fecha, p.totalCentimos, pa.nombre AS partner FROM pedidos p "
            + "JOIN partners pa ON pa.id = p.partnerId WHERE p.id = :id")
    public abstract PedidoConPartner pedidoPorId(long id);

    @Query("SELECT * FROM detalle_pedido WHERE pedidoId = :id ORDER BY id")
    public abstract List<DetallePedido> lineasDePedido(long id);

    @Update
    public abstract void actualizarLinea(DetallePedido linea);

    @Delete
    public abstract void borrarLinea(DetallePedido linea);

    @Query("UPDATE pedidos SET totalCentimos = :total WHERE id = :id")
    public abstract void actualizarTotal(long id, long total);

    // Al borrar el pedido, sus líneas se borran solas (ON DELETE CASCADE en detalle_pedido)
    @Query("DELETE FROM pedidos WHERE id = :id")
    public abstract void borrarPedido(long id);

    // Guarda las cantidades nuevas: las líneas con cantidad 0 se quitan y se recalcula el total.
    // Se hace todo junto (si algo falla, no se guarda nada a medias)
    @Transaction
    public void guardarCambiosPedido(long idPedido, List<DetallePedido> lineas) {
        long total = 0;
        for (DetallePedido d : lineas) {
            if (d.cantidad == 0) {
                borrarLinea(d);
            } else {
                actualizarLinea(d);
                total += d.precioCentimos * d.cantidad;
            }
        }
        actualizarTotal(idPedido, total);
    }
}
