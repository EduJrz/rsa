package com.example.rsa_demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Cuerpo de respuesta cuando ocurre un error")
public class ErrorResponse {

    @Schema(description = "Código HTTP del error", example = "404")
    private int status;

    @Schema(description = "Descripción del error", example = "Mensaje no encontrado con id: 5")
    private String message;

    @Schema(description = "Momento en que ocurrió el error")
    private LocalDateTime timestamp;

    public ErrorResponse(int status, String message) {
        this.status    = status;
        this.message   = message;
        this.timestamp = LocalDateTime.now();
    }

    public int getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
