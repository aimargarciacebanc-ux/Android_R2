package com.alumno.decasport.seguridad;

import at.favre.lib.crypto.bcrypt.BCrypt;

/**
 * Utilidad para la generación y verificación de contraseñas
 * <p>
 * Usa bcrypt para generar el hash, la sal y su coste ya se incluye,
 * por lo que solo hace falta guardar el String en la base de datos.
 * No es necesario instanciar, ya que son métodos estáticos.
 * </p>
 * @author Unai
 * @version 1.0
 * @since 2026-12-02
 */
public class PasswordUtils {

    /**
     * Genera el hash de una contraseña usando bcrypt con un coste de 12 (12^2 iteraciones).
     * @param psw Array de caracteres que contiene el String de la contraseña
     * @return Cadena que contiene el hash de la contraseña
     */
    public static String generarHash(char[] psw) {
        return BCrypt.withDefaults().hashToString(12, psw);
    }

    /**
     * Comprueba si la contraseña introducida coincide con el hash guardado en la base de datos
     * @param psw Array de caracteres que contiene el String de la contraseña
     * @param hash Cadena que contiene el hash almacenado en la base de datos
     * @return {@code true} Si la contraseña coincide con el hash, {@code false} en caso contrario
     */
    public static boolean verificarHash(char[] psw, String hash) {
        return BCrypt.verifyer().verify(psw, hash).verified;
    }

}