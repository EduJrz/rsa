package com.example.rsa_demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response del endpoint de descifrado")
public class DecryptResponse {

    @Schema(description = "Texto plano original descifrado", example = "Hola mundo")
    private String message;

    public DecryptResponse() {
    }

    public DecryptResponse(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
