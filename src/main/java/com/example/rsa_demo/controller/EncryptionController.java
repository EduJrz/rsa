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
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mensaje cifrado correctamente",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = EncryptResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno al cifrar",
                    content = @Content)
    })
    @PostMapping("/encrypt")
    public ResponseEntity<EncryptResponse> encrypt(@RequestBody EncryptRequest request) {
        EncryptResponse response = encryptionService.encryptAndSave(request.getMessage());
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Descifrar mensaje por ID",
            description = "Busca el token JWE en la base de datos por su id, lo descifra con la clave privada RSA y devuelve el texto original."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mensaje descifrado correctamente",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = DecryptResponse.class))),
            @ApiResponse(responseCode = "404", description = "No existe ningún mensaje con ese id",
                    content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno al descifrar",
                    content = @Content)
    })
    @GetMapping("/decrypt/{id}")
    public ResponseEntity<DecryptResponse> decrypt(
            @Parameter(description = "ID del mensaje guardado en base de datos", example = "1")
            @PathVariable Long id) {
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
    public ResponseEntity<List<MessageEntity>> listMessages() {
        return ResponseEntity.ok(encryptionService.listAll());
    }
}
