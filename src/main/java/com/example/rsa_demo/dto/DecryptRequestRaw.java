package com.example.rsa_demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Petición para descifrar un token puro desde un JSON")
public class DecryptRequestRaw {

    @Schema(description = "Token JWE a descifrar", example = "eyJhbG...")
    private String token;

    // Constructores
    public DecryptRequestRaw() {
    }

    public DecryptRequestRaw(String token) {
        this.token = token;
    }

    // Getters y Setters
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}
