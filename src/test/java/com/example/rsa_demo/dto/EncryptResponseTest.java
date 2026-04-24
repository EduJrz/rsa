package com.example.rsa_demo.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EncryptResponseTest {
    @Test
    void testGettersAndSetters() {
        EncryptResponse res = new EncryptResponse();
        res.setId(1L);
        res.setEncrypted("token");
        assertEquals(1L, res.getId());
        assertEquals("token", res.getEncrypted());
    }

    @Test
    void testConstructor() {
        EncryptResponse res = new EncryptResponse(1L, "token");
        assertEquals(1L, res.getId());
        assertEquals("token", res.getEncrypted());
    }
}