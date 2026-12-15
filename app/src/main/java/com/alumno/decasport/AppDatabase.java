/**
 * Base de datos SQLite de la app (decasport.db). Une las tablas con sus DAO
 * y se abre una sola vez. Cada tabla nueva se añade en "entities".
 * Autor: Aimar (Reto 2)
 */

package com.alumno.decasport;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.annotation.NonNull;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Base de datos SQLite de la app
@Database(entities = {Producto.class, Usuario.class, Partner.class, Pedido.class, DetallePedido.class, Visita.class}, version = 7, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    // Da acceso a las consultas de productos
    public abstract ProductoDao productoDao();
    public abstract UsuarioDao usuarioDao();
    public abstract GestionDao gestionDao();
    public abstract PartnerDao partnerDao();
    // Modificar y dar de baja partners y pedidos
    public abstract MantenimientoDao mantenimientoDao();

    // Conserva los productos y usuarios de la versión anterior.
    public static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("CREATE TABLE IF NOT EXISTS partners (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, nombre TEXT, nif TEXT, direccion TEXT, telefono TEXT, email TEXT, fechaAlta TEXT, exportado INTEGER NOT NULL)");
            db.execSQL("CREATE TABLE IF NOT EXISTS pedidos (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, partnerId INTEGER NOT NULL, fecha TEXT, totalCentimos INTEGER NOT NULL, FOREIGN KEY(partnerId) REFERENCES partners(id) ON UPDATE NO ACTION ON DELETE NO ACTION)");
            db.execSQL("CREATE INDEX IF NOT EXISTS index_pedidos_partnerId ON pedidos(partnerId)");
            db.execSQL("CREATE TABLE IF NOT EXISTS detalle_pedido (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, pedidoId INTEGER NOT NULL, codigoProducto TEXT, nombreProducto TEXT, cantidad INTEGER NOT NULL, precioCentimos INTEGER NOT NULL, FOREIGN KEY(pedidoId) REFERENCES pedidos(id) ON UPDATE NO ACTION ON DELETE CASCADE)");
            db.execSQL("CREATE INDEX IF NOT EXISTS index_detalle_pedido_pedidoId ON detalle_pedido(pedidoId)");
        }
    };
    // Conserva los productos y usuarios de la versión anterior.
    public static final Migration MIGRATION_4_5 = new Migration(4, 5) {
        @Override public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("CREATE TABLE IF NOT EXISTS partners (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, nombre TEXT, nif TEXT, direccion TEXT, telefono TEXT, email TEXT, fechaAlta TEXT, exportado INTEGER NOT NULL)");
            db.execSQL("CREATE TABLE IF NOT EXISTS pedidos (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, partnerId INTEGER NOT NULL, fecha TEXT, totalCentimos INTEGER NOT NULL, FOREIGN KEY(partnerId) REFERENCES partners(id) ON UPDATE NO ACTION ON DELETE NO ACTION)");
            db.execSQL("CREATE INDEX IF NOT EXISTS index_pedidos_partnerId ON pedidos(partnerId)");
            db.execSQL("CREATE TABLE IF NOT EXISTS detalle_pedido (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, pedidoId INTEGER NOT NULL, codigoProducto TEXT, nombreProducto TEXT, cantidad INTEGER NOT NULL, precioCentimos INTEGER NOT NULL, FOREIGN KEY(pedidoId) REFERENCES pedidos(id) ON UPDATE NO ACTION ON DELETE CASCADE)");
            db.execSQL("CREATE INDEX IF NOT EXISTS index_detalle_pedido_pedidoId ON detalle_pedido(pedidoId)");
        }
    };

    public static final Migration MIGRATION_5_6 = new Migration(5, 6) {
        @Override public void migrate(@NonNull SupportSQLiteDatabase db) {
            // La v5 de develop pudo crear partners sin estas columnas (según el móvil): se añaden solo si faltan
            java.util.Set<String> cols = new java.util.HashSet<>();
            try (android.database.Cursor c = db.query("PRAGMA table_info(partners)")) {
                while (c.moveToNext()) cols.add(c.getString(c.getColumnIndexOrThrow("name")));
            }
            if (!cols.contains("idRemoto")) db.execSQL("ALTER TABLE partners ADD COLUMN idRemoto INTEGER");
            if (!cols.contains("contacto")) db.execSQL("ALTER TABLE partners ADD COLUMN contacto TEXT");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_partners_idRemoto ON partners(idRemoto)");
            db.execSQL("CREATE TABLE IF NOT EXISTS visitas (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, partnerId INTEGER NOT NULL, comercial TEXT, fecha TEXT, hora TEXT, motivo TEXT, FOREIGN KEY(partnerId) REFERENCES partners(id) ON UPDATE NO ACTION ON DELETE NO ACTION)");
            db.execSQL("CREATE INDEX IF NOT EXISTS index_visitas_partnerId ON visitas(partnerId)");
        }
    };

    // Guarda qué comercial dio de alta cada partner
    public static final Migration MIGRATION_6_7 = new Migration(6, 7) {
        @Override public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE partners ADD COLUMN comercial TEXT");
        }
    };

    private static volatile AppDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;

    // Hilos para usar la base de datos sin bloquear la pantalla
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    // Abre la base de datos una sola vez para toda la app
    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "decasport.db")
                            .addMigrations(MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}