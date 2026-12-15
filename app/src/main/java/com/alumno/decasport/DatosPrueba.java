/**
 * Datos que pone la propia app: los productos de prueba (por si nunca ha llegado nada
 * de la API), el usuario admin y el tipo y la foto que la API no manda.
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

    // La API manda los productos sin tipo ni foto: se los ponemos según su código (el id de la API).
    // Si algún día la API los manda, se dejan los suyos
    public static void completarDatosApi(Producto p) {
        String tipo;
        String imagen;
        switch (p.getCodigo()) {
            case "1": tipo = "Fútbol";  imagen = "fut_bal_001"; break;
            case "2": tipo = "Pádel";   imagen = "pad_pal_001"; break;
            case "3": tipo = "Running"; imagen = "run_zap_001"; break;
            case "4": tipo = "Fitness"; imagen = "fit_esb_001"; break;
            case "5": tipo = "Fitness"; imagen = "fit_man_001"; break;
            case "6": tipo = "Fitness"; imagen = "fit_bic_001"; break;
            default:  tipo = null;      imagen = null;
        }
        if (p.getTipo() == null) p.setTipo(tipo);
        if (p.getImagen() == null) p.setImagen(imagen);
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