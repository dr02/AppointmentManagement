package com.flm.appointment.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityScheme.Type;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;

@Configuration
public class SwaggerConfig {
	@Bean
    @Profile({"dev", "qa"})
    public OpenAPI devOpenAPI() {
        return new OpenAPI()
        		.addServersItem(new Server().url("/").description("API Gateway"))
        		.info(new Info()
        		.title("Hospital Management API (Local)")
        		.version("1.0")
        		.description("RESTful APIs for Hospital Management"))
        		.addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
        		.components(new Components().addSecuritySchemes("bearerAuth", new SecurityScheme()
        				.name("bearerAuth")
        				.type(Type.HTTP)
        				.scheme("bearer")
        				.bearerFormat("JWT")));
    }
}
