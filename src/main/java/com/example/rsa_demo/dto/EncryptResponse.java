package com.example.rsa_demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response del endpoint de cifrado")
public class EncryptResponse {

    @Schema(description = "ID del registro guardado en base de datos", example = "1")
    private Long id;

    @Schema(description = "Token JWE compacto (5 partes separadas por '.')", example = "eyJhbGciOiJSU0EtT0FFUC0yNTYiLCJlbmMiOiJBMjU2R0NNIn0...")
    private String encrypted;

    public EncryptResponse() {
    }

    public EncryptResponse(Long id, String encrypted) {
        this.id = id;
        this.encrypted = encrypted;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEncrypted() {
        return encrypted;
    }

    public void setEncrypted(String encrypted) {
        this.encrypted = encrypted;
    }
}