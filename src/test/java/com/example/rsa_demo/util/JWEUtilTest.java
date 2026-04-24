package com.example.rsa_demo.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JWEUtil — Cifrado y descifrado JWE")
class JWEUtilTest {

    @TempDir
    Path tempDir;

    private JWEUtil jweUtil;

    @BeforeEach
    void setUp() throws Exception {
        String pubPath = tempDir.resolve("public_key.pem").toString();
        String privPath = tempDir.resolve("private_key.pem").toString();
        RSAUtil rsaUtil = new RSAUtil(pubPath, privPath);
        jweUtil = new JWEUtil(rsaUtil);
    }

    @Test
    @DisplayName("encrypt() devuelve un token JWE no nulo y no vacío")
    void encryptShouldReturnNonEmptyToken() {
        String token = jweUtil.encrypt("Hola mundo");
        assertNotNull(token, "El token JWE no debe ser null");
        assertFalse(token.isBlank(), "El token JWE no debe estar vacío");
    }

    @Test
    @DisplayName("encrypt() devuelve un token con 5 partes separadas por '.'")
    void encryptShouldReturnCompactJweSerialization() {
        String token = jweUtil.encrypt("test");
        String[] parts = token.split("\\.");
        assertEquals(5, parts.length, "Un token JWE compacto debe tener exactamente 5 partes");
    }

    @Test
    @DisplayName("decrypt() recupera el texto plano original")
    void decryptShouldReturnOriginalPlainText() {
        String plainText = "Mensaje secreto";
        String token = jweUtil.encrypt(plainText);
        String decrypted = jweUtil.decrypt(token);
        assertEquals(plainText, decrypted);
    }

    @Test
    @DisplayName("decrypt() con token inválido lanza excepción")
    void decryptWithInvalidTokenShouldThrow() {
        assertThrows(RuntimeException.class, () -> jweUtil.decrypt("token.invalido.aqui.no.sirve"));
    }
}
