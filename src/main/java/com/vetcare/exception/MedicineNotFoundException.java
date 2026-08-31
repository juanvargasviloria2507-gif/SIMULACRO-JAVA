package com.vetcare.exception;

// Excepción de negocio: MedicineNotFoundException
public class MedicineNotFoundException extends Exception {

    public MedicineNotFoundException(String message) {
        super(message);
    }

    public MedicineNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
