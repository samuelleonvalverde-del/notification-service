package com.redsocial.notification_service.entrypoint.exception;

import com.redsocial.notification_service.domain.exception.InvalidEventException;
import com.redsocial.notification_service.domain.exception.NotificationDomainException;
import com.redsocial.notification_service.domain.exception.PublishNotificationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Manejador centralizado de excepciones para logging y auditoría.
 *
 * NOTA: Este servicio NO expone endpoints REST, por lo que no se utiliza @RestControllerAdvice.
 * El manejo de excepciones se realiza a nivel de:
 * - EventProcessingFacade: Deserialización y transformación
 * - ProcessLikeNotificationUseCase: Validación de eventos
 * - MqttEventConsumerAdapter: Manejo de errores del canal MQTT
 *
 * Esta clase proporciona utilidades para logging consistente de errores.
 */
@Slf4j
@Component
public class GlobalExceptionHandler {

    /**
     * Registra un evento de InvalidEventException con contexto estructurado.
     */
    public void handleInvalidEventException(InvalidEventException e) {
        log.warn("✗ InvalidEventException - Evento inválido: {}", e.getMessage());
        if (e.getCause() != null) {
            log.debug("  Causa: {}", e.getCause().getMessage(), e.getCause());
        }
    }

    /**
     * Registra un evento de PublishNotificationException.
     * (No se utiliza en este servicio consumidor MQTT puro)
     */
    public void handlePublishNotificationException(PublishNotificationException e) {
        log.error("✗ PublishNotificationException: {}", e.getMessage(), e);
    }

    /**
     * Registra un evento de NotificationDomainException genérica.
     */
    public void handleNotificationDomainException(NotificationDomainException e) {
        log.error("✗ NotificationDomainException: {}", e.getMessage(), e);
    }

    /**
     * Registra una excepción genérica no controlada.
     */
    public void handleGenericException(Exception e) {
        log.error("✗ Excepción no controlada", e);
    }
}

