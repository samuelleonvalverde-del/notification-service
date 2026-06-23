package com.redsocial.notification_service.application.usecase;

import com.redsocial.notification_service.domain.event.LikeCreatedEvent;
import com.redsocial.notification_service.domain.exception.InvalidEventException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Caso de uso para procesar eventos de likes recibidos desde MQTT.
 * Encapsula la lógica de negocio de validación y procesamiento de eventos.
 * Implementa el principio Single Responsibility (SOLID S).
 *
 * Este caso de uso actúa como observador de eventos MQTT y es responsable de:
 * 1. Validar la estructura del evento
 * 2. Registrar el evento en logs estructurados
 * 3. Permitir auditoria y monitoreo del flujo de eventos
 */
@Slf4j
@Service
public class ProcessLikeNotificationUseCase {

    /**
     * Procesa un evento de like recibido del servicio de likes.
     * Valida el evento y lo registra en logs para auditoría y monitoreo.
     *
     * @param event El evento MQTT recibido del servicio de likes
     * @throws InvalidEventException Si el evento es inválido o contiene datos incompletos
     */
    public void execute(LikeCreatedEvent event) {
        log.debug("Iniciando procesamiento de evento de like: {}", event);

        // Validación del evento
        validateEvent(event);

        // Registrar el evento en logs estructurados para auditoría
        log.info("Evento LIKE_CREATED procesado correctamente - " +
                "PostId: {}, UserId: {}, TotalLikes: {}, Timestamp: {}",
                event.getPostId(), event.getUserId(), event.getTotalLikes(), event.getEventTimestamp());

        // Información detallada para debugging
        log.debug("Detalles completos del evento: [" +
                "event={}, postId={}, userId={}, totalLikes={}, timestamp={}]",
                event.getPostId(),
                event.getUserId(),
                event.getTotalLikes(),
                event.getEventTimestamp());
    }

    /**
     * Valida que el evento contenga todos los campos requeridos y sean válidos.
     * Asegura que solo eventos bien formados se procesen.
     *
     * @param event El evento a validar
     * @throws InvalidEventException Si el evento es inválido
     */
    private void validateEvent(LikeCreatedEvent event) {
        if (event == null) {
            log.warn("Se recibió un evento nulo");
            throw new InvalidEventException("El evento no puede ser nulo");
        }

        if (event.getPostId() == null) {
            log.warn("Evento con postId vacío: {}", event);
            throw new InvalidEventException("El postId no puede estar vacío");
        }

        if (event.getUserId() == null) {
            log.warn("Evento con userId vacío: postId={}", event.getPostId());
            throw new InvalidEventException("El userId no puede estar vacío");
        }

        if (event.getTotalLikes() == null || event.getTotalLikes() < 0) {
            log.warn("Evento con totalLikes inválido: {}", event.getTotalLikes());
            throw new InvalidEventException("El totalLikes debe ser un número no negativo");
        }

        log.debug("Validación de evento exitosa: postId={}, userId={}",
                event.getPostId(), event.getUserId());
    }
}

