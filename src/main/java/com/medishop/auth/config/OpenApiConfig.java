package com.medishop.auth.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${deploy.env:development}")
    private String environment;

    @Bean
    public OpenAPI authServiceAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Auth Service API")
                        .description("Authentication & Authorization Microservice for MediShop Platform")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("MediShop API Support")
                                .email("api-support@medishop.com")
                                .url("https://medishop.com/support"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")))
                .servers(getServers())
                .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
                .components(new Components()
                        .addSecuritySchemes("Bearer Authentication",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Enter JWT token obtained from /api/auth/login endpoint")));
    }

    private List<Server> getServers() {
        if ("production".equalsIgnoreCase(environment)) {
            return List.of(
                    new Server().url("https://api.medishop.com").description("Production Server")
            );
        } else if ("staging".equalsIgnoreCase(environment)) {
            return List.of(
                    new Server().url("https://staging-api.medishop.com").description("Staging Server"),
                    new Server().url("http://localhost:8080").description("Local Development Server")
            );
        } else {
            return List.of(
                    new Server().url("http://localhost:8080").description("Local Development Server")
            );
        }
    }
}
