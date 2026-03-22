package com.gopinath.poc.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI 3 / Swagger configuration.
 *
 * Once the app starts, visit:
 *   Swagger UI:   http://localhost:8080/swagger-ui.html
 *   OpenAPI JSON: http://localhost:8080/v3/api-docs
 *
 * Swagger lets you:
 *  - Browse all endpoints grouped by tag
 *  - Execute API calls directly from the browser (no Postman needed)
 *  - See request/response schemas
 *  - Download the API spec for code generation
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI paymentOpenAPI() {
        return new OpenAPI()
                .info(apiInfo())
                .servers(List.of(localServer()))
                .tags(List.of(
                        new Tag().name("Payments").description("Full CRUD operations for payment management"),
                        new Tag().name("Stats").description("Dashboard summary statistics")
                ));
    }

    private Info apiInfo() {
        return new Info()
                .title("React POC — Payment Dashboard API")
                .description("""
                        Spring Boot 4.0.1 REST API for the React Payment Dashboard POC.
                        
                        **Author:** Gopinath Rao Anumantha Rao
                        
                        **React Concepts Demonstrated:**
                        - useState, useEffect, useMemo, useContext
                        - Custom hooks, controlled forms, list rendering
                        - Full CRUD wired to this API
                        
                        **Stack:** Spring Boot 4.0.1 · Spring Framework 7.0 · Java 21 · H2 · JPA
                        """)
                .version("1.0.0")
                .contact(new Contact()
                        .name("Gopinath Rao Anumantha Rao")
                        .email("gopinath.rao@example.com"))
                .license(new License()
                        .name("MIT License")
                        .url("https://opensource.org/licenses/MIT"));
    }

    private Server localServer() {
        return new Server()
                .url("http://localhost:8080")
                .description("Local Development Server");
    }
}
