package com.redsocial.notification_service.domain.port;

import com.redsocial.notification_service.domain.event.LikeCreatedEvent;

/**
 * Puerto de salida - Define la interfaz para registrar y auditar eventos procesados.
 * Implementa el principio de Dependency Inversion (SOLID D).
 *
 * Este puerto es responsable de persistir o registrar eventos para auditoría y monitoreo.
 * La implementación podría incluir almacenamiento, métricas, o logging adicional.
 */
public interface NotificationPublisherPort {

    /**
     * Registra un evento procesado exitosamente para auditoría.
     *
     * @param event El evento que fue procesado
     */
    void recordProcessedEvent(LikeCreatedEvent event);

    /**
     * Registra un error en el procesamiento de un evento.
     *
     * @param event El evento que falló
     * @param error Descripción del error
     */
    void recordFailedEvent(LikeCreatedEvent event, String error);
}

