package com.vetcare.exception;

// Excepción de negocio: OwnerNotFoundException
public class OwnerNotFoundException extends Exception {

    public OwnerNotFoundException(String message) {
        super(message);
    }

    public OwnerNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
