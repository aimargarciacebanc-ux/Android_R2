/**
 * Productos de prueba mientras no hay API. Los usa cualquier pantalla que lea
 * productos, para que existan aunque no se haya abierto antes el catálogo.
 * Autor: Aimar (Reto 2)
 */
package com.alumno.decasport;

import java.util.ArrayList;
import java.util.List;
import com.alumno.decasport.seguridad.PasswordUtils;

public class DatosPrueba {

    // Si la tabla de productos está vacía, mete los 10 productos de prueba.
    // Hay que llamarlo dentro de AppDatabase.databaseWriteExecutor, nunca en la pantalla
    public static void cargarProductosSiFaltan(AppDatabase db) {
        if (db.productoDao().contar() == 0) {
            db.productoDao().insertarTodos(productos());
        }
    }

    // Usuario de prueba con todos los permisos: admin / admin123.
    // Si no existe, lo crea con la contraseña cifrada, igual que el registro.
    // Hay que llamarlo dentro de AppDatabase.databaseWriteExecutor, nunca en la pantalla
    public static void cargarAdminSiFalta(UsuarioDao dao) {
        if (dao.buscarPorUsuario("admin") == null) {
            String hash = PasswordUtils.generarHash("admin123".toCharArray());
            dao.registrarUsuario(new Usuario("admin", hash, "admin"));
        }
    }
    // Productos del Reto 1
    private static List<Producto> productos() {
        List<Producto> lista = new ArrayList<>();
        lista.add(crearProducto("RUN-ZAP-001", "Zapatillas running Aero 2", "Running", 89.90, 59));
        lista.add(crearProducto("RUN-CAM-001", "Camiseta técnica Breeze", "Running", 19.95, 117));
        lista.add(crearProducto("MON-MOC-001", "Mochila de montaña 30L", "Montaña", 59.90, 54));
        lista.add(crearProducto("MON-BOT-001", "Botas de senderismo Pirineo", "Montaña", 119.00, 26));
        lista.add(crearProducto("MON-CHA-001", "Chaqueta impermeable", "Montaña", 84.90, 24));
        lista.add(crearProducto("FIT-MAN-001", "Mancuernas 10 kg (par)", "Fitness", 39.90, 18));
        lista.add(crearProducto("FIT-ESB-001", "Esterilla de yoga", "Fitness", 16.95, 50));
        lista.add(crearProducto("FUT-BAL-001", "Balón de fútbol talla 5", "Fútbol", 22.90, 42));
        lista.add(crearProducto("CIC-CAS-001", "Casco de ciclismo", "Ciclismo", 49.90, 33));
        lista.add(crearProducto("NAT-GAF-001", "Gafas de natación", "Natación", 12.95, 88));
        return lista;
    }

    private static Producto crearProducto(String codigo, String nombre, String tipo, double precio, int existencias) {
        Producto p = new Producto();
        p.setCodigo(codigo);
        p.setNombre(nombre);
        p.setTipo(tipo);
        p.setPrecio(precio);
        p.setExistencias(existencias);
        // Nombre de su foto en res/drawable: el código en minúsculas y con "_" (RUN-ZAP-001 -> run_zap_001)
        p.setImagen(codigo.toLowerCase().replace("-", "_"));
        return p;
    }
}