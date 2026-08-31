package com.vetcare.exception;

// Excepción de negocio: InvalidAppointmentStateException
public class InvalidAppointmentStateException extends Exception {

    public InvalidAppointmentStateException(String message) {
        super(message);
    }

    public InvalidAppointmentStateException(String message, Throwable cause) {
        super(message, cause);
    }
}
