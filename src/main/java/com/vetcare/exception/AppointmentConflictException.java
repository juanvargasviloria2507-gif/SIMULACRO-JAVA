package com.vetcare.exception;

// Excepción de negocio: AppointmentConflictException
public class AppointmentConflictException extends Exception {

    public AppointmentConflictException(String message) {
        super(message);
    }

    public AppointmentConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}
