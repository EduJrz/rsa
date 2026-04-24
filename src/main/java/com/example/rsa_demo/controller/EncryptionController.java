package com.example.rsa_demo.controller;

import com.example.rsa_demo.dto.DecryptResponse;
import com.example.rsa_demo.dto.EncryptRequest;
import com.example.rsa_demo.dto.EncryptResponse;
import com.example.rsa_demo.entity.MessageEntity;
import com.example.rsa_demo.service.EncryptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import com.example.rsa_demo.dto.DecryptRequestRaw;

@Tag(name = "Encryption", description = "Cifrado y descifrado de mensajes con JWE (RSA-OAEP-256 + AES-256-GCM)")
@RestController
public class EncryptionController {

    private final EncryptionService encryptionService;

    public EncryptionController(EncryptionService encryptionService) {
        this.encryptionService = encryptionService;
    }

    @Operation(
            summary = "Cifrar mensaje",
            description = "Cifra el texto plano con JWE, lo persiste en la base de datos y devuelve el id junto con el token JWE compacto."
    )
    @ApiResponse(responseCode = "200", description = "Mensaje cifrado correctamente",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = EncryptResponse.class)))
    @ApiResponse(responseCode = "500", description = "Error interno al cifrar",
            content = @Content)
    @PostMapping("/encrypt")
    public ResponseEntity<EncryptResponse> encrypt(
            @RequestBody String plainText,
            @RequestHeader(value = "X-Source", defaultValue = "direct") String xSource) {

        System.out.println(">>> Entró a POST /encrypt");
        
        EncryptResponse response = encryptionService.encryptAndSave(plainText, xSource);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Descifrar token crudo (JWE)",
            description = "Toma un JSON con un token JWE y lo descifra utilizando la clave privada RSA sin depender de la base de datos."
    )
    @ApiResponse(responseCode = "200", description = "Mensaje descifrado correctamente",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = DecryptResponse.class)))
    @ApiResponse(responseCode = "500", description = "Error interno al descifrar el token",
            content = @Content)
    @PostMapping("/decrypt")
    public ResponseEntity<DecryptResponse> decryptRaw(
            @RequestBody DecryptRequestRaw request) {

        System.out.println(">>> Entró a POST /decrypt (Puro)");
        
        DecryptResponse response = encryptionService.decryptRaw(request.getToken());
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Descifrar mensaje por ID",
            description = "Busca el token JWE en la base de datos por su id, lo descifra con la clave privada RSA y devuelve el texto original."
    )
    @ApiResponse(responseCode = "200", description = "Mensaje descifrado correctamente",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = DecryptResponse.class)))
    @ApiResponse(responseCode = "404", description = "No existe ningún mensaje con ese id",
            content = @Content)
    @ApiResponse(responseCode = "500", description = "Error interno al descifrar",
            content = @Content)
    @GetMapping("/decrypt/{id}")
    public ResponseEntity<DecryptResponse> decrypt(
            @Parameter(description = "ID del mensaje guardado en base de datos", example = "1")
            @PathVariable Long id,
            @RequestParam(defaultValue = "false") boolean testRetry,
            @RequestParam(defaultValue = "false") boolean testCircuitBreaker
    ) throws InterruptedException {

        System.out.println(">>> Entró a GET /decrypt/" + id);

        // Prueba de Retry: fuerza lentitud para provocar timeout en el gateway
        if (testRetry) {
            System.out.println(">>> Simulando lentitud para probar RETRY...");
            Thread.sleep(3000);
        }

        // Prueba de Circuit Breaker: fuerza fallo controlado
        if (testCircuitBreaker) {
            System.out.println(">>> Simulando error para probar CIRCUIT BREAKER...");
            throw new RuntimeException("Fallo forzado en /decrypt para probar Circuit Breaker");
        }

        DecryptResponse response = encryptionService.decryptById(id);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Listar todos los mensajes",
            description = "Devuelve todos los registros guardados en la base de datos. Útil para verificar que el texto cifrado es ilegible."
    )
    @ApiResponse(responseCode = "200", description = "Lista de mensajes",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    array = @ArraySchema(schema = @Schema(implementation = MessageEntity.class))))
    @GetMapping("/messages")
    public ResponseEntity<List<MessageEntity>> listMessages(
            @RequestParam(defaultValue = "false") boolean testRetry,
            @RequestParam(defaultValue = "false") boolean testCircuitBreaker
    ) throws InterruptedException {

        System.out.println(">>> Entró a GET /messages");

        // Prueba de Retry: mete retraso
        if (testRetry) {
            System.out.println(">>> Simulando lentitud para probar RETRY...");
            Thread.sleep(3000);
        }

        // Prueba de Circuit Breaker: lanza error a propósito
        if (testCircuitBreaker) {
            System.out.println(">>> Simulando error para probar CIRCUIT BREAKER...");
            throw new RuntimeException("Fallo forzado en /messages para probar Circuit Breaker");
        }

        return ResponseEntity.ok(encryptionService.listAll());
    }

    public ResponseEntity<DecryptResponse> decrypt(long l) {

        return null;
    }

    public ResponseEntity<List<MessageEntity>> listMessages() {

        return null;
    }
}