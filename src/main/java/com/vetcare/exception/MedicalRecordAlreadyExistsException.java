package com.vetcare.exception;

// Excepción de negocio: MedicalRecordAlreadyExistsException
public class MedicalRecordAlreadyExistsException extends Exception {

    public MedicalRecordAlreadyExistsException(String message) {
        super(message);
    }

    public MedicalRecordAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }
}
