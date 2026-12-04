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

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Base de datos SQLite de la app
@Database(entities = {Producto.class, Usuario.class}, version = 3, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    // Da acceso a las consultas de productos
    public abstract ProductoDao productoDao();
    public abstract UsuarioDao usuarioDao();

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
                            .fallbackToDestructiveMigration(true)
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}