package com.example.rsa_demo.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ErrorResponseTest {
    @Test
    void testConstructorAndGetters() {
        ErrorResponse res = new ErrorResponse(404, "Not Found");
        assertEquals(404, res.getStatus());
        assertEquals("Not Found", res.getMessage());
        assertNotNull(res.getTimestamp());
    }
}