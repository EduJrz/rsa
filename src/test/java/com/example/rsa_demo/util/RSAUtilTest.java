package com.example.rsa_demo.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitarios para RSAUtil.
 *
 * Usa @TempDir de JUnit 5 para crear una carpeta temporal limpia
 * en cada ejecución, sin tocar los archivos reales del proyecto.
 */
@DisplayName("RSAUtil — Gestión de llaves PEM")
class RSAUtilTest {

    @TempDir
    Path tempDir;

    private String publicKeyPath;
    private String privateKeyPath;

    @BeforeEach
    void setUp() {
        publicKeyPath  = tempDir.resolve("public_key.pem").toString();
        privateKeyPath = tempDir.resolve("private_key.pem").toString();
    }

    // ── Generación de llaves ─────────────────────────────────────────────────

    @Test
    @DisplayName("Genera un par de llaves RSA cuando los archivos NO existen")
    void shouldGenerateKeysWhenFilesDoNotExist() throws Exception {
        RSAUtil rsaUtil = new RSAUtil(publicKeyPath, privateKeyPath);

        assertNotNull(rsaUtil.getPublicKey(),  "La clave pública no debe ser null");
        assertNotNull(rsaUtil.getPrivateKey(), "La clave privada no debe ser null");
        assertEquals("RSA", rsaUtil.getPublicKey().getAlgorithm(),  "Algoritmo de clave pública debe ser RSA");
        assertEquals("RSA", rsaUtil.getPrivateKey().getAlgorithm(), "Algoritmo de clave privada debe ser RSA");
    }

    @Test
    @DisplayName("Persiste los archivos PEM en disco al generar el par")
    void shouldPersistPemFilesAfterGeneration() throws Exception {
        new RSAUtil(publicKeyPath, privateKeyPath);

        assertTrue(tempDir.resolve("public_key.pem").toFile().exists(),
                "public_key.pem debe existir en disco");
        assertTrue(tempDir.resolve("private_key.pem").toFile().exists(),
                "private_key.pem debe existir en disco");
    }

    // ── Carga de llaves ──────────────────────────────────────────────────────

    @Test
    @DisplayName("Carga las llaves correctamente cuando los archivos PEM ya existen")
    void shouldLoadExistingKeysFromPemFiles() throws Exception {
        // Primera instancia: genera y guarda
        RSAUtil first = new RSAUtil(publicKeyPath, privateKeyPath);

        // Segunda instancia: carga desde disco
        RSAUtil second = new RSAUtil(publicKeyPath, privateKeyPath);

        assertEquals(
                first.getPublicKey().getEncoded().length,
                second.getPublicKey().getEncoded().length,
                "Las claves públicas cargadas deben tener la misma longitud de codificación"
        );
        assertArrayEquals(
                first.getPrivateKey().getEncoded(),
                second.getPrivateKey().getEncoded(),
                "La clave privada cargada debe ser idéntica a la generada originalmente"
        );
    }

    @Test
    @DisplayName("Las llaves cargadas desde PEM son funcionalmente equivalentes (cifrado cruzado)")
    void loadedKeysShouldBeUsableForEncryptionRoundTrip() throws Exception {
        // Genera y guarda
        new RSAUtil(publicKeyPath, privateKeyPath);

        // Carga y verifica que JWEUtil puede usarlos exitosamente
        RSAUtil loaded = new RSAUtil(publicKeyPath, privateKeyPath);
        JWEUtil jweUtil = new JWEUtil(loaded);

        String plainText = "Mensaje de prueba";
        String jweToken  = jweUtil.encrypt(plainText);
        String decrypted = jweUtil.decrypt(jweToken);

        assertEquals(plainText, decrypted, "El texto descifrado con llaves cargadas desde PEM debe coincidir");
    }
}
