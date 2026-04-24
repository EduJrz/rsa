package com.example.rsa_demo.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EncryptRequestTest {
    @Test
    void testGettersAndSetters() {
        EncryptRequest req = new EncryptRequest();
        req.setMessage("test");
        assertEquals("test", req.getMessage());
    }

    @Test
    void testConstructor() {
        EncryptRequest req = new EncryptRequest("test");
        assertEquals("test", req.getMessage());
    }
}