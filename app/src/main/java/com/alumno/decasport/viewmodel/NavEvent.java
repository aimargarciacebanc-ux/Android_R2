package com.alumno.decasport.viewmodel;

public abstract class NavEvent {
    private NavEvent() {}

    public static final class IrAInicio extends NavEvent {
        public final String usr;
        public final String rol;
        public IrAInicio(String usr, String rol) {
            this.usr = usr;
            this.rol = rol;
        }
    }
    public static final class IrARegistro extends NavEvent {}
}