package com.vetcare.exception;

// Excepción de negocio: DuplicateVeterinarianLicenseException
public class DuplicateVeterinarianLicenseException extends Exception {

    public DuplicateVeterinarianLicenseException(String message) {
        super(message);
    }

    public DuplicateVeterinarianLicenseException(String message, Throwable cause) {
        super(message, cause);
    }
}
