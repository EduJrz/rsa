package com.example.rsa_demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Request para cifrar un mensaje")
public class EncryptRequest {

    @Schema(description = "Texto plano a cifrar", example = "Hola mundo")
    private String message;

    public EncryptRequest() {
    }

    public EncryptRequest(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
