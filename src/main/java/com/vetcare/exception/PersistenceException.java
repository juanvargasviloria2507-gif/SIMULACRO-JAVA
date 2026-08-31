package com.vetcare.exception;

// Envuelve errores técnicos de persistencia (SQLException, etc.) para no exponerlos directo al usuario
public class PersistenceException extends Exception {

    public PersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
