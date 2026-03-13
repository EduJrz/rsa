package com.example.rsa_demo.service;

import com.example.rsa_demo.dto.DecryptResponse;
import com.example.rsa_demo.dto.EncryptResponse;
import com.example.rsa_demo.entity.MessageEntity;
import com.example.rsa_demo.repository.MessageRepository;
import com.example.rsa_demo.util.JWEUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("EncryptionService — Lógica de cifrado y descifrado")
class EncryptionServiceTest {

    @Mock
    private JWEUtil jweUtil;

    @Mock
    private MessageRepository messageRepository;

    @InjectMocks
    private EncryptionService encryptionService;

    // ── encryptAndSave ───────────────────────────────────────────────────────

    @Test
    @DisplayName("encryptAndSave() cifra el texto y persiste la entidad en BD")
    void encryptAndSave_shouldEncryptAndPersist() throws Exception {
        // Arrange
        String plainText = "Hola mundo";
        String fakeToken = "eyJ.abc.def.ghi.jkl";

        MessageEntity savedEntity = new MessageEntity(plainText, fakeToken, LocalDateTime.now());
        savedEntity.setId(1L);

        when(jweUtil.encrypt(plainText)).thenReturn(fakeToken);
        when(messageRepository.save(any(MessageEntity.class))).thenReturn(savedEntity);

        // Act
        EncryptResponse response = encryptionService.encryptAndSave(plainText);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(fakeToken, response.getEncrypted());

        verify(jweUtil, times(1)).encrypt(plainText);
        verify(messageRepository, times(1)).save(any(MessageEntity.class));
    }

    @Test
    @DisplayName("encryptAndSave() lanza ResponseStatusException cuando JWEUtil falla")
    void encryptAndSave_shouldThrowWhenEncryptFails() throws Exception {
        when(jweUtil.encrypt(any())).thenThrow(new RuntimeException("Error de cifrado simulado"));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> encryptionService.encryptAndSave("texto")
        );

        assertEquals(500, ex.getStatusCode().value(),
                "Debe devolver HTTP 500 cuando el cifrado falla");
        verify(messageRepository, never()).save(any());
    }

    // ── decryptById ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("decryptById() encuentra la entidad, descifra y devuelve el texto original")
    void decryptById_shouldDecryptAndReturnPlainText() throws Exception {
        // Arrange
        String fakeToken = "eyJ.abc.def.ghi.jkl";
        String plainText = "Mensaje secreto";
        MessageEntity entity = new MessageEntity(plainText, fakeToken, LocalDateTime.now());
        entity.setId(42L);

        when(messageRepository.findById(42L)).thenReturn(Optional.of(entity));
        when(jweUtil.decrypt(fakeToken)).thenReturn(plainText);

        // Act
        DecryptResponse response = encryptionService.decryptById(42L);

        // Assert
        assertNotNull(response);
        assertEquals(plainText, response.getMessage());

        verify(messageRepository, times(1)).findById(42L);
        verify(jweUtil, times(1)).decrypt(fakeToken);
    }

    @Test
    @DisplayName("decryptById() lanza ResponseStatusException 404 cuando el id no existe")
    void decryptById_shouldThrow404WhenNotFound() throws Exception {
        when(messageRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> encryptionService.decryptById(99L)
        );

        assertEquals(404, ex.getStatusCode().value());
        verify(jweUtil, never()).decrypt(any());
    }

    @Test
    @DisplayName("decryptById() lanza ResponseStatusException 500 cuando JWEUtil falla al descifrar")
    void decryptById_shouldThrow500WhenDecryptFails() throws Exception {
        String fakeToken = "eyJ.abc.def.ghi.jkl";
        MessageEntity entity = new MessageEntity("texto", fakeToken, LocalDateTime.now());
        entity.setId(1L);

        when(messageRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(jweUtil.decrypt(fakeToken)).thenThrow(new RuntimeException("Token corrompido"));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> encryptionService.decryptById(1L));

        assertEquals(500, ex.getStatusCode().value());
    }

    // ── listAll ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("listAll() devuelve todos los mensajes de la BD")
    void listAll_shouldReturnAllEntities() {
        List<MessageEntity> entities = List.of(
                new MessageEntity("a", "token1", LocalDateTime.now()),
                new MessageEntity("b", "token2", LocalDateTime.now()));
        when(messageRepository.findAll()).thenReturn(entities);

        List<MessageEntity> result = encryptionService.listAll();

        assertEquals(2, result.size());
        verify(messageRepository, times(1)).findAll();
    }
}
