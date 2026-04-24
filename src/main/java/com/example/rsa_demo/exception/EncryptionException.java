package com.example.rsa_demo.exception;

/**
 * Excepción lanzada cuando ocurre un error durante el cifrado
 * o descifrado de mensajes con JWE/RSA.
 */
public class EncryptionException extends RuntimeException {

    public EncryptionException(String message, Throwable cause) {
        super(message, cause);
    }
}
