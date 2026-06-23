package com.redsocial.notification_service.domain.exception;

/**
 * Excepción base para errores del dominio del servicio de notificaciones.
 * Implementa el manejo centralizado de excepciones en la capa de dominio.
 */
public class NotificationDomainException extends RuntimeException {
    public NotificationDomainException(String message) {
        super(message);
    }

    public NotificationDomainException(String message, Throwable cause) {
        super(message, cause);
    }
}

