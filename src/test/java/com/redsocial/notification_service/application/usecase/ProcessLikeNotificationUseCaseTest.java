package com.redsocial.notification_service.application.usecase;

import com.redsocial.notification_service.domain.event.LikeCreatedEvent;
import com.redsocial.notification_service.domain.exception.InvalidEventException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitarios para ProcessLikeNotificationUseCase.
 *
 * Propósito:
 * - Verificar validación correcta de eventos MQTT
 * - Asegurar que eventos válidos se procesan sin excepciones
 * - Confirmar que eventos inválidos lanzan InvalidEventException
 *
 * Nota: Este caso de uso es un consumidor MQTT puro que:
 * - Valida eventos
 * - Los registra en logs estructurados
 * - NO pubblica a WebSocket ni realiza otras transformaciones
 */
@ExtendWith(MockitoExtension.class)
class ProcessLikeNotificationUseCaseTest {

    @InjectMocks
    private ProcessLikeNotificationUseCase useCase;

    @BeforeEach
    void setUp() {
        // No necesita setup adicional porque no tiene dependencias externas
    }

    // ================= Tests de Validación =================

    @Test
    void testExecute_WithValidEvent_SuccessfullyProcesses() {
        // Given - Un evento válido con todos los campos requeridos
        LikeCreatedEvent event = LikeCreatedEvent.builder()
                .event("LIKE_CREATED")
                .postId("123")
                .userId("456")
                .totalLikes(16)
                .timestamp(System.currentTimeMillis())
                .build();

        // When - Se procesa el evento
        assertDoesNotThrow(() -> useCase.execute(event));
        // Then - No debe lanzar excepción
    }

    @Test
    void testExecute_WithNullEvent_ThrowsInvalidEventException() {
        // Given
        LikeCreatedEvent event = null;

        // When & Then
        InvalidEventException exception = assertThrows(
                InvalidEventException.class,
                () -> useCase.execute(event)
        );
        assertEquals("El evento no puede ser nulo", exception.getMessage());
    }

    @Test
    void testExecute_WithNullPostId_ThrowsInvalidEventException() {
        // Given
        LikeCreatedEvent event = LikeCreatedEvent.builder()
                .event("LIKE_CREATED")
                .postId(null)
                .userId("456")
                .totalLikes(16)
                .timestamp(System.currentTimeMillis())
                .build();

        // When & Then
        InvalidEventException exception = assertThrows(
                InvalidEventException.class,
                () -> useCase.execute(event)
        );
        assertEquals("El postId no puede estar vacío", exception.getMessage());
    }

    @Test
    void testExecute_WithEmptyPostId_ThrowsInvalidEventException() {
        // Given
        LikeCreatedEvent event = LikeCreatedEvent.builder()
                .event("LIKE_CREATED")
                .postId("")
                .userId("456")
                .totalLikes(16)
                .timestamp(System.currentTimeMillis())
                .build();

        // When & Then
        InvalidEventException exception = assertThrows(
                InvalidEventException.class,
                () -> useCase.execute(event)
        );
        assertEquals("El postId no puede estar vacío", exception.getMessage());
    }

    @Test
    void testExecute_WithNullUserId_ThrowsInvalidEventException() {
        // Given
        LikeCreatedEvent event = LikeCreatedEvent.builder()
                .event("LIKE_CREATED")
                .postId("123")
                .userId(null)
                .totalLikes(16)
                .timestamp(System.currentTimeMillis())
                .build();

        // When & Then
        InvalidEventException exception = assertThrows(
                InvalidEventException.class,
                () -> useCase.execute(event)
        );
        assertEquals("El userId no puede estar vacío", exception.getMessage());
    }

    @Test
    void testExecute_WithEmptyUserId_ThrowsInvalidEventException() {
        // Given
        LikeCreatedEvent event = LikeCreatedEvent.builder()
                .event("LIKE_CREATED")
                .postId("123")
                .userId("")
                .totalLikes(16)
                .timestamp(System.currentTimeMillis())
                .build();

        // When & Then
        InvalidEventException exception = assertThrows(
                InvalidEventException.class,
                () -> useCase.execute(event)
        );
        assertEquals("El userId no puede estar vacío", exception.getMessage());
    }

    @Test
    void testExecute_WithNullTotalLikes_ThrowsInvalidEventException() {
        // Given
        LikeCreatedEvent event = LikeCreatedEvent.builder()
                .event("LIKE_CREATED")
                .postId("123")
                .userId("456")
                .totalLikes(null)
                .timestamp(System.currentTimeMillis())
                .build();

        // When & Then
        InvalidEventException exception = assertThrows(
                InvalidEventException.class,
                () -> useCase.execute(event)
        );
        assertEquals("El totalLikes debe ser un número no negativo", exception.getMessage());
    }

    @Test
    void testExecute_WithNegativeTotalLikes_ThrowsInvalidEventException() {
        // Given
        LikeCreatedEvent event = LikeCreatedEvent.builder()
                .event("LIKE_CREATED")
                .postId("123")
                .userId("456")
                .totalLikes(-1)
                .timestamp(System.currentTimeMillis())
                .build();

        // When & Then
        InvalidEventException exception = assertThrows(
                InvalidEventException.class,
                () -> useCase.execute(event)
        );
        assertEquals("El totalLikes debe ser un número no negativo", exception.getMessage());
    }

    @Test
    void testExecute_WithEmptyEventType_ThrowsInvalidEventException() {
        // Given
        LikeCreatedEvent event = LikeCreatedEvent.builder()
                .event("")
                .postId("123")
                .userId("456")
                .totalLikes(16)
                .timestamp(System.currentTimeMillis())
                .build();

        // When & Then
        InvalidEventException exception = assertThrows(
                InvalidEventException.class,
                () -> useCase.execute(event)
        );
        assertEquals("El tipo de evento debe estar especificado", exception.getMessage());
    }

    @Test
    void testExecute_WithNullEventType_ThrowsInvalidEventException() {
        // Given
        LikeCreatedEvent event = LikeCreatedEvent.builder()
                .event(null)
                .postId("123")
                .userId("456")
                .totalLikes(16)
                .timestamp(System.currentTimeMillis())
                .build();

        // When & Then
        InvalidEventException exception = assertThrows(
                InvalidEventException.class,
                () -> useCase.execute(event)
        );
        assertEquals("El tipo de evento debe estar especificado", exception.getMessage());
    }

    // ================= Edge Cases =================

    @Test
    void testExecute_WithZeroTotalLikes_SuccessfullyProcesses() {
        // Given - Un evento válido con totalLikes = 0 (evento válido)
        LikeCreatedEvent event = LikeCreatedEvent.builder()
                .event("LIKE_CREATED")
                .postId("123")
                .userId("456")
                .totalLikes(0)
                .timestamp(System.currentTimeMillis())
                .build();

        // When & Then
        assertDoesNotThrow(() -> useCase.execute(event));
    }

    @Test
    void testExecute_WithHighTotalLikes_SuccessfullyProcesses() {
        // Given - Un evento válido con número alto de likes
        LikeCreatedEvent event = LikeCreatedEvent.builder()
                .event("LIKE_CREATED")
                .postId("999")
                .userId("888")
                .totalLikes(1000000)
                .timestamp(System.currentTimeMillis())
                .build();

        // When & Then
        assertDoesNotThrow(() -> useCase.execute(event));
    }
}

