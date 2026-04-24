package com.example.rsa_demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import com.fasterxml.jackson.databind.ObjectMapper;

@Schema(description = "Response del endpoint de descifrado")
public class DecryptResponse {

    private static final ObjectMapper mapper = new ObjectMapper();

    @Schema(description = "Texto plano original descifrado", example = "Hola mundo")
    private Object message;

    public DecryptResponse() {
    }

    public DecryptResponse(String message) {
        try {
            this.message = mapper.readValue(message, Object.class);
        } catch (Exception e) {
            this.message = message;
        }
    }

    public Object getMessage() {
        return message;
    }

    public void setMessage(Object message) {
        this.message = message;
    }
}
