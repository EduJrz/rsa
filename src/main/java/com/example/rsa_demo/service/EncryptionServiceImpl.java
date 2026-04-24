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
import java.util.List;

@Service
public class EncryptionServiceImpl implements EncryptionService {

    private final JWEUtil jweUtil;
    private final MessageRepository messageRepository;

    public EncryptionServiceImpl(JWEUtil jweUtil, MessageRepository messageRepository) {
        this.jweUtil = jweUtil;
        this.messageRepository = messageRepository;
    }

    @Override
    public EncryptResponse encryptAndSave(String plainText, String xSource) {
        try {
            String jweToken = jweUtil.encrypt(plainText);

            MessageEntity entity = new MessageEntity(plainText, jweToken, LocalDateTime.now());
            MessageEntity saved = messageRepository.save(entity);

            return new EncryptResponse(saved.getId(), saved.getEncryptedMessage(), xSource);
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al cifrar el mensaje: " + e.getMessage(), e);
        }
    }

    @Override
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

    @Override
    public DecryptResponse decryptRaw(String jweToken) {
        try {
            String decrypted = jweUtil.decrypt(jweToken);
            return new DecryptResponse(decrypted);
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al descifrar el token puro: " + e.getMessage(), e);
        }
    }

    @Override
    public List<MessageEntity> listAll() {
        return messageRepository.findAll();
    }
}
