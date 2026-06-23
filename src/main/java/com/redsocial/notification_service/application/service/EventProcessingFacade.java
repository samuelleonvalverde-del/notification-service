package com.redsocial.notification_service.application.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.redsocial.notification_service.application.usecase.ProcessLikeNotificationUseCase;
import com.redsocial.notification_service.domain.event.LikeCreatedEvent;
import com.redsocial.notification_service.domain.exception.InvalidEventException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;

/**
 * Servicio Facade que centraliza el procesamiento de eventos MQTT.
 *
 * Patrón: Facade Pattern
 * Responsabilidades:
 * 1. Actúa como punto central de orquestación
 * 2. Deserializa JSON del payload MQTT a objetos de dominio
 * 3. Delega al caso de uso específico para procesamiento
 * 4. Maneja excepciones de forma centralizada
 * 5. Proporciona logging estructurado del pipeline completo
 *
 * Ventajas:
 * - Simplifica la interfaz para el adaptador MQTT
 * - Centraliza la transformación de datos
 * - Facilita la adición de nuevos casos de uso
 * - Proporciona un punto único para añadir cross-cutting concerns (métricas, auditoría)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EventProcessingFacade {

    private final ProcessLikeNotificationUseCase processLikeNotificationUseCase;
    private final ObjectMapper objectMapper;

    /**
     * Procesa un mensaje MQTT recibido del servicio de likes.
     *
     * Flujo:
     * 1. Recibe payload JSON del adaptador MQTT
     * 2. Deserializa a LikeCreatedEvent
     * 3. Valida estructura y campos obligatorios
     * 4. Delega al caso de uso ProcessLikeNotificationUseCase
     * 5. Registra resultado en logs
     *
     * @param messagePayload El payload JSON del mensaje MQTT recibido del broker
     * @throws InvalidEventException Si el mensaje no cumple estructura esperada
     */
    public void processLikeEvent(String messagePayload) {
        log.debug("▶ Iniciando procesamiento de evento MQTT desde adaptador");
        log.trace("  Payload recibido: {}", messagePayload);

        try {
            // Deserializar el JSON a objeto de dominio
            LikeCreatedEvent event = objectMapper.readValue(messagePayload, LikeCreatedEvent.class);
            log.debug("░ Deserialización exitosa - Event: {}", event);

            // Asignar timestamp si no viene en el evento
            if (event.getEventTimestamp() == null) {
                event.setEventTimestamp(Instant.now());
                log.trace("  Timestamp asignado automáticamente: {}", event.getEventTimestamp());
            }

            // Delegar al caso de uso específico
            processLikeNotificationUseCase.execute(event);

            log.debug("✓ Evento MQTT procesado exitosamente por Façade");

        } catch (com.fasterxml.jackson.core.JsonParseException e) {
            log.warn("✗ Error de formato JSON en payload MQTT: {}", e.getMessage());
            throw new InvalidEventException("Error al deserializar el evento MQTT - Formato JSON inválido", e);
        } catch (InvalidEventException e) {
            log.warn("✗ Evento MQTT inválido: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("✗ Error inesperado procesando evento MQTT: {}", e.getMessage(), e);
            throw new InvalidEventException("Error al procesar evento MQTT", e);
        }
    }

    /**
     * Procesa un evento LikeCreatedEvent directamente (sin deserialización).
     * Útil para:
     * - Procesamiento desde otras fuentes
     * - Pruebas unitarias e integración
     * - Reprocesamiento de eventos
     *
     * @param event El evento de dominio a procesar
     */
    public void processLikeEvent(LikeCreatedEvent event) {
        log.debug("▶ Procesando evento de like directamente en Façade");
        log.trace("  Evento: {}", event);

        try {
            // Asignar timestamp si no viene en el evento
            if (event.getEventTimestamp() == null) {
                event.setEventTimestamp(Instant.now());
            }

            processLikeNotificationUseCase.execute(event);

            log.debug("✓ Evento procesado exitosamente");

        } catch (InvalidEventException e) {
            log.warn("✗ Evento inválido: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("✗ Error procesando evento: {}", e.getMessage(), e);
            throw new InvalidEventException("Error al procesar evento", e);
        }
    }
}

