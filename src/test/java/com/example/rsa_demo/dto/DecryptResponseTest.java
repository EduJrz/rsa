package com.example.rsa_demo.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DecryptResponseTest {
    @Test
    void testGettersAndSetters() {
        DecryptResponse res = new DecryptResponse();
        res.setMessage("test");
        assertEquals("test", res.getMessage());
    }

    @Test
    void testConstructor() {
        DecryptResponse res = new DecryptResponse("test");
        assertEquals("test", res.getMessage());
    }

    @Test
    void testConstructorWithJSON() {
        DecryptResponse res = new DecryptResponse("{\"key\":\"value\"}");
        assertNotNull(res.getMessage());
        assertTrue(res.getMessage() instanceof java.util.Map);
    }
}