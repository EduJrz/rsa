package com.example.rsa_demo.entity;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class MessageEntityTest {

    @Test
    void testMessageEntityGettersAndSetters() {
        MessageEntity entity = new MessageEntity();
        
        Long id = 1L;
        String original = "Original";
        String encrypted = "Encrypted";
        LocalDateTime now = LocalDateTime.now();

        entity.setId(id);
        entity.setOriginalMessage(original);
        entity.setEncryptedMessage(encrypted);
        entity.setCreatedAt(now);

        assertEquals(id, entity.getId());
        assertEquals(original, entity.getOriginalMessage());
        assertEquals(encrypted, entity.getEncryptedMessage());
        assertEquals(now, entity.getCreatedAt());
    }

    @Test
    void testMessageEntityConstructor() {
        String original = "Original";
        String encrypted = "Encrypted";
        LocalDateTime now = LocalDateTime.now();

        MessageEntity entity = new MessageEntity(original, encrypted, now);

        assertNull(entity.getId());
        assertEquals(original, entity.getOriginalMessage());
        assertEquals(encrypted, entity.getEncryptedMessage());
        assertEquals(now, entity.getCreatedAt());
    }
}
