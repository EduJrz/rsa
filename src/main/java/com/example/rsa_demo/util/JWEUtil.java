package com.example.rsa_demo.util;

import com.nimbusds.jose.EncryptionMethod;
import com.nimbusds.jose.JWEAlgorithm;
import com.nimbusds.jose.JWEHeader;
import com.nimbusds.jose.JWEObject;
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.RSADecrypter;
import com.nimbusds.jose.crypto.RSAEncrypter;
import org.springframework.stereotype.Component;

import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

@Component
public class JWEUtil {

    private final RSAUtil rsaUtil;

    public JWEUtil(RSAUtil rsaUtil) {
        this.rsaUtil = rsaUtil;
    }

    /**
     * Cifra un texto plano y devuelve un token JWE compacto.
     *
     * @param plainText texto plano a cifrar
     * @return token JWE serializado (5 partes separadas por '.')
     * @throws Exception si el proceso de cifrado falla
     */
    public String encrypt(String plainText) throws Exception {
        JWEHeader header = new JWEHeader(
                JWEAlgorithm.RSA_OAEP_256,
                EncryptionMethod.A256GCM);

        JWEObject jweObject = new JWEObject(header, new Payload(plainText));
        jweObject.encrypt(new RSAEncrypter((RSAPublicKey) rsaUtil.getPublicKey()));

        return jweObject.serialize();
    }

    /**
     * Descifra un token JWE compacto y devuelve el texto plano original.
     *
     * @param jweToken token JWE serializado
     * @return texto plano original
     * @throws Exception si el token es inválido o la llave privada no corresponde
     */
    public String decrypt(String jweToken) throws Exception {
        JWEObject jweObject = JWEObject.parse(jweToken);
        jweObject.decrypt(new RSADecrypter((RSAPrivateKey) rsaUtil.getPrivateKey()));
        return jweObject.getPayload().toString();
    }
}
