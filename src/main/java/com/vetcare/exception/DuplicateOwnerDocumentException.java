package com.vetcare.exception;

// Excepción de negocio: DuplicateOwnerDocumentException
public class DuplicateOwnerDocumentException extends Exception {

    public DuplicateOwnerDocumentException(String message) {
        super(message);
    }

    public DuplicateOwnerDocumentException(String message, Throwable cause) {
        super(message, cause);
    }
}
