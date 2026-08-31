package com.vetcare.exception;

// Excepción de negocio: PetNotFoundException
public class PetNotFoundException extends Exception {

    public PetNotFoundException(String message) {
        super(message);
    }

    public PetNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
