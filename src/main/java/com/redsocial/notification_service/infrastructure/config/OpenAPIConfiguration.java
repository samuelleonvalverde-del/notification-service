package com.redsocial.notification_service.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de OpenAPI/Swagger para documentación técnica del servicio.
 */
@Slf4j
@Configuration
public class OpenAPIConfiguration {

    @Bean
    public OpenAPI notificationServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Notification Service API")
                        .description("Microservicio especializado en comunicación en tiempo real. " +
                                "Consume eventos MQTT del servicio de likes y los retransmite a través de WebSocket.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Red Social Team")
                                .email("team@redsocial.com")));
    }
}

