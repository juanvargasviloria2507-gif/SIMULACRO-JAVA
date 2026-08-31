package com.vetcare.exception;

// Excepción de negocio: InactiveOwnerException
public class InactiveOwnerException extends Exception {

    public InactiveOwnerException(String message) {
        super(message);
    }

    public InactiveOwnerException(String message, Throwable cause) {
        super(message, cause);
    }
}
