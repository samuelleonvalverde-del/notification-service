package com.redsocial.notification_service.domain.exception;

/**
 * Excepción lanzada cuando un evento recibido es inválido o malformado.
 */
public class InvalidEventException extends NotificationDomainException {
    public InvalidEventException(String message) {
        super(message);
    }

    public InvalidEventException(String message, Throwable cause) {
        super(message, cause);
    }
}

