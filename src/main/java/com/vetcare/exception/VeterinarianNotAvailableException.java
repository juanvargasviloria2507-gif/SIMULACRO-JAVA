package com.vetcare.exception;

// Excepción de negocio: VeterinarianNotAvailableException
public class VeterinarianNotAvailableException extends Exception {

    public VeterinarianNotAvailableException(String message) {
        super(message);
    }

    public VeterinarianNotAvailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
