package com.alumno.decasport.viewmodel;

import java.io.NotActiveException;

/**
 * Representa un evento de navegación emitido por el ViewModel.
 * La Activity lo observa y decide a qué pantalla ir según el subtipo recibido.
 * El constructor privado impide crear subclases fuera de esta clase.
 */
public abstract class NavEvent {
    private NavEvent() {}

    /**
     * Evento para navegar a la pantalla de inicio tras un login correcto.
     * Transporta los datos que necesita la pantalla destino.
     */
    public static final class IrAInicio extends NavEvent {
        public final String usr;
        public final String rol;

        /**
         * Crea el evento con los datos del usuario.
         *
         * @param usr nombre del usuario.
         * @param rol rol del usuario.
         */
        public IrAInicio(String usr, String rol) {
            this.usr = usr;
            this.rol = rol;
        }
    }

    /**
     * Evento para navegar a la pantalla de registro.
     */
    public static final class IrARegistro extends NavEvent {}

    /**
     * Evento para navegar a la pantalla de login
     */
    public static final class IrALogin extends NavEvent {}
}