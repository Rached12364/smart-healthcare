package com.msd.healthcare.rest;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class RestServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(RestServiceApplication.class, args);
    }

    @Bean
    OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
                .title("Portail Patient & Rendez-vous")
                .version("1.0")
                .description("Service 2 (REST) : rendez-vous (CRUD), creneaux, ordonnances, profil patient, urgences"));
    }
}
