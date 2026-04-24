package com.example.rsa_demo.controller;

import com.example.rsa_demo.dto.DecryptResponse;
import com.example.rsa_demo.dto.EncryptRequest;
import com.example.rsa_demo.dto.EncryptResponse;
import com.example.rsa_demo.entity.MessageEntity;
import com.example.rsa_demo.service.EncryptionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;


import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("EncryptionController — Delegación a EncryptionService")
class EncryptionControllerTest {

    @Mock
    private EncryptionService encryptionService;

    @InjectMocks
    private EncryptionController encryptionController;

    @Test
    @DisplayName("encrypt() delega al servicio y devuelve HTTP 200")
    void encrypt_shouldDelegateToServiceAndReturn200() throws Exception {
        String plainText  = "{\"type\":\"TRANSFER\"}";
        String fakeToken  = "eyJ.aaa.bbb.ccc.ddd";
        EncryptResponse resp = new EncryptResponse(1L, fakeToken);

        when(encryptionService.encryptAndSave(plainText, "direct")).thenReturn(resp);

        ResponseEntity<EncryptResponse> result = encryptionController.encrypt(plainText, "direct");

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(1L, result.getBody().getId());
        assertEquals(fakeToken, result.getBody().getEncrypted());

        verify(encryptionService, times(1)).encryptAndSave(plainText, "direct");
    }

    @Test
    @DisplayName("decrypt() delega al servicio y devuelve HTTP 200")
    void decrypt_shouldDelegateToServiceAndReturn200() {
        DecryptResponse resp = new DecryptResponse("Hola mundo");
        when(encryptionService.decryptById(1L)).thenReturn(resp);

        ResponseEntity<DecryptResponse> result = encryptionController.decrypt(1L);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals("Hola mundo", result.getBody().getMessage());

        verify(encryptionService, times(1)).decryptById(1L);
    }

    @Test
    @DisplayName("listMessages() devuelve HTTP 200 con la lista de entidades")
    void listMessages_shouldReturn200WithList() {
        List<MessageEntity> entities = List.of(
                new MessageEntity("a", "token1", LocalDateTime.now()),
                new MessageEntity("b", "token2", LocalDateTime.now())
        );
        when(encryptionService.listAll()).thenReturn(entities);

        ResponseEntity<List<MessageEntity>> result = encryptionController.listMessages();

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(2, result.getBody().size());

        verify(encryptionService, times(1)).listAll();
    }
}