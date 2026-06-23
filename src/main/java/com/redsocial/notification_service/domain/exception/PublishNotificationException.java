package com.redsocial.notification_service.domain.exception;

/**
 * Excepción lanzada cuando falla la publicación de una notificación.
 */
public class PublishNotificationException extends NotificationDomainException {
    public PublishNotificationException(String message) {
        super(message);
    }

    public PublishNotificationException(String message, Throwable cause) {
        super(message, cause);
    }
}

