package com.example.rsa_demo.service;

import com.example.rsa_demo.dto.DecryptResponse;
import com.example.rsa_demo.dto.EncryptResponse;
import com.example.rsa_demo.entity.MessageEntity;
import com.example.rsa_demo.repository.MessageRepository;
import com.example.rsa_demo.util.JWEUtil;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
public class EncryptionService {

    private final JWEUtil jweUtil;
    private final MessageRepository messageRepository;

    public EncryptionService(JWEUtil jweUtil, MessageRepository messageRepository) {
        this.jweUtil = jweUtil;
        this.messageRepository = messageRepository;
    }

    /**
     * Cifra el texto plano con JWE (RSA-OAEP-256 + AES-256-GCM), persiste
     * el token resultante en la BD y devuelve el id junto con el token JWE.
     *
     * @param plainText texto plano a cifrar
     * @return EncryptResponse con id y token JWE
     */
    public EncryptResponse encryptAndSave(String plainText) {
        try {
            String jweToken = jweUtil.encrypt(plainText);

            MessageEntity entity = new MessageEntity(plainText, jweToken, LocalDateTime.now());
            MessageEntity saved = messageRepository.save(entity);

            return new EncryptResponse(saved.getId(), saved.getEncryptedMessage());
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al cifrar el mensaje: " + e.getMessage(), e);
        }
    }

    /**
     * Busca el registro en BD por id, descifra el token JWE con la
     * clave privada RSA y devuelve el mensaje original.
     *
     * @param id identificador del mensaje guardado
     * @return DecryptResponse con el texto plano original
     */
    public DecryptResponse decryptById(Long id) {
        MessageEntity entity = messageRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Mensaje no encontrado con id: " + id));
        try {
            String decrypted = jweUtil.decrypt(entity.getEncryptedMessage());
            return new DecryptResponse(decrypted);
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al descifrar el mensaje: " + e.getMessage(), e);
        }
    }

    /**
     * Devuelve todos los mensajes guardados en la BD.
     *
     * @return lista de todas las entidades MessageEntity
     */
    public java.util.List<MessageEntity> listAll() {
        return messageRepository.findAll();
    }
}
