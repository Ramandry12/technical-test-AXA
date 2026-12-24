package com.catalog.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI 3 / Swagger UI configuration with JWT Bearer authentication support.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI productCatalogOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Product Catalog Management API")
                        .version("1.0.0")
                        .description("CQRS Product Management REST API with JWT authentication, PostgreSQL, Redis caching, and async handlers"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Paste the JWT token obtained from /api/auth/login or /api/auth/register")));
    }
}
