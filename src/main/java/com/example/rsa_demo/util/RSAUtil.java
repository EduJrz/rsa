package com.example.rsa_demo.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Component
public class RSAUtil {

    private final PublicKey publicKey;
    private final PrivateKey privateKey;

    /**
     * @param publicKeyPath  ruta al archivo PEM de la clave pública
     * @param privateKeyPath ruta al archivo PEM de la clave privada
     */
    public RSAUtil(
            @Value("${rsa.public-key-path}") String publicKeyPath,
            @Value("${rsa.private-key-path}") String privateKeyPath) throws GeneralSecurityException, IOException {

        Path pubPath = Paths.get(publicKeyPath);
        Path privPath = Paths.get(privateKeyPath);

        if (Files.exists(pubPath) && Files.exists(privPath)) {
            // ── Cargar llaves existentes ──────────────────────────────────
            this.publicKey = loadPublicKey(pubPath);
            this.privateKey = loadPrivateKey(privPath);
        } else {
            // ── Generar par nuevo y persistir ─────────────────────────────
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            KeyPair keyPair = generator.generateKeyPair();
            this.publicKey = keyPair.getPublic();
            this.privateKey = keyPair.getPrivate();

            saveKey(pubPath, publicKey.getEncoded(), "PUBLIC KEY");
            saveKey(privPath, privateKey.getEncoded(), "PRIVATE KEY");
        }
    }

    // ── Accesores ────────────────────────────────────────────────────────────

    public PublicKey getPublicKey() {
        return publicKey;
    }

    public PrivateKey getPrivateKey() {
        return privateKey;
    }

    /**
     * Escribe los bytes DER de una llave como archivo PEM con cabecera/footer.
     */
    private void saveKey(Path path, byte[] keyBytes, String type) throws IOException {
        String pem = "-----BEGIN " + type + "-----\n"
                + Base64.getMimeEncoder(64, new byte[] { '\n' }).encodeToString(keyBytes)
                + "\n-----END " + type + "-----\n";
        Files.createDirectories(path.getParent());
        Files.writeString(path, pem);
    }

    /**
     * Lee un archivo PEM de clave pública
     */
    private PublicKey loadPublicKey(Path path) throws GeneralSecurityException, IOException {
        byte[] der = decodePem(Files.readString(path));
        return KeyFactory.getInstance("RSA")
                .generatePublic(new X509EncodedKeySpec(der));
    }

    /**
     * Lee un archivo PEM de clave privada.
     */
    private PrivateKey loadPrivateKey(Path path) throws GeneralSecurityException, IOException {
        byte[] der = decodePem(Files.readString(path));
        return KeyFactory.getInstance("RSA")
                .generatePrivate(new PKCS8EncodedKeySpec(der));
    }

    /**
     * Elimina cabecera, footer y saltos de línea de un bloque PEM y
     * devuelve los bytes DER crudos.
     */
    private byte[] decodePem(String pem) {
        String base64 = pem
                .replaceAll("-----BEGIN [^-]+-----", "")
                .replaceAll("-----END [^-]+-----", "")
                .replaceAll("\\s", "");
        return Base64.getDecoder().decode(base64);
    }
}
