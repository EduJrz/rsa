package com.example.rsa_demo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("RSA Demo API")
                        .version("1.0.0")
                        .description(
                                "API de demostración de cifrado híbrido JWE. " +
                                "Los mensajes se cifran con RSA-OAEP-256 + AES-256-GCM " +
                                "y se almacenan en base de datos como tokens JWE compactos."
                        )
                );
    }
}
