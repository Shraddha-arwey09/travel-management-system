
package com.example.travelmanagementsystem.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {

        // Name of the JWT security scheme
        final String securitySchemeName = "Bearer Authentication";

        return new OpenAPI()

                // API documentation details
                .info(new Info()
                        .title("Travel Management System API")
                        .version("1.0")
                        .description(
                                "REST APIs for flight search, booking management and user authentication"
                        )
                )

                // Define JWT Bearer authentication
                .components(new Components()
                        .addSecuritySchemes(
                                securitySchemeName,
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Enter your JWT token")
                        )
                )

                // Apply JWT authentication to API operations
                .addSecurityItem(
                        new SecurityRequirement()
                                .addList(securitySchemeName)
                );
    }
}
