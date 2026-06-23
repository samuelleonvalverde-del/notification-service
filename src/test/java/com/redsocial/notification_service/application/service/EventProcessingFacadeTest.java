package com.redsocial.notification_service.application.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.redsocial.notification_service.application.usecase.ProcessLikeNotificationUseCase;
import com.redsocial.notification_service.domain.event.LikeCreatedEvent;
import com.redsocial.notification_service.domain.exception.InvalidEventException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests unitarios para EventProcessingFacade.
 *
 * Propósito:
 * - Verificar deserialización correcta de JSON a LikeCreatedEvent
 * - Confirmar manejo de errores de formato JSON
 * - Validar flujo de procesamiento desde payload hasta caso de uso
 * - Asegurar que excepciones se propagan correctamente
 */
@ExtendWith(MockitoExtension.class)
class EventProcessingFacadeTest {

    @Mock
    private ProcessLikeNotificationUseCase processLikeNotificationUseCase;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private EventProcessingFacade facade;

    private ObjectMapper realObjectMapper;

    @BeforeEach
    void setUp() {
        // Usar un ObjectMapper real para los tests
        realObjectMapper = new ObjectMapper();
    }

    @Test
    void testProcessLikeEvent_WithValidJsonIncludingUserId_DeserializesAndProcesses() throws Exception {
        // Given - Payload con userId incluido
        String jsonPayload = "{\"event\":\"LIKE_CREATED\",\"postId\":\"123\",\"userId\":\"456\",\"totalLikes\":16}";
        LikeCreatedEvent expectedEvent = LikeCreatedEvent.builder()
                .event("LIKE_CREATED")
                .postId("123")
                .userId("456")
                .totalLikes(16)
                .build();

        when(objectMapper.readValue(jsonPayload, LikeCreatedEvent.class))
                .thenReturn(expectedEvent);

        // When
        facade.processLikeEvent(jsonPayload);

        // Then
        verify(processLikeNotificationUseCase, times(1)).execute(expectedEvent);
    }

    @Test
    void testProcessLikeEvent_WithValidJson_DeserializesAndProcesses() throws Exception {
        // Given
        String jsonPayload = "{\"event\":\"LIKE_CREATED\",\"postId\":\"123\",\"userId\":\"456\",\"totalLikes\":16}";
        LikeCreatedEvent expectedEvent = LikeCreatedEvent.builder()
                .event("LIKE_CREATED")
                .postId("123")
                .userId("456")
                .totalLikes(16)
                .build();

        when(objectMapper.readValue(jsonPayload, LikeCreatedEvent.class))
                .thenReturn(expectedEvent);

        // When
        facade.processLikeEvent(jsonPayload);

        // Then
        verify(processLikeNotificationUseCase, times(1)).execute(expectedEvent);
    }

    @Test
    void testProcessLikeEvent_WithInvalidJson_ThrowsInvalidEventException() throws Exception {
        // Given
        String invalidJson = "{invalid json}";
        when(objectMapper.readValue(invalidJson, LikeCreatedEvent.class))
                .thenThrow(new com.fasterxml.jackson.core.JsonParseException(null, "Invalid JSON"));

        // When & Then
        assertThrows(InvalidEventException.class, () -> facade.processLikeEvent(invalidJson));
        verify(processLikeNotificationUseCase, never()).execute(any());
    }

    @Test
    void testProcessLikeEvent_WithEventObject_ProcessesDirectly() {
        // Given
        LikeCreatedEvent event = LikeCreatedEvent.builder()
                .event("LIKE_CREATED")
                .postId("456")
                .userId("789")
                .totalLikes(25)
                .build();

        // When
        facade.processLikeEvent(event);

        // Then
        verify(processLikeNotificationUseCase, times(1)).execute(event);
    }

    @Test
    void testProcessLikeEvent_WhenUseCaseThrowsException_PropagatesIt() throws Exception {
        // Given
        String jsonPayload = "{\"event\":\"LIKE_CREATED\",\"postId\":\"789\",\"userId\":\"999\",\"totalLikes\":5}";
        LikeCreatedEvent event = LikeCreatedEvent.builder()
                .event("LIKE_CREATED")
                .postId("789")
                .userId("999")
                .totalLikes(5)
                .build();

        when(objectMapper.readValue(jsonPayload, LikeCreatedEvent.class))
                .thenReturn(event);
        doThrow(new InvalidEventException("Invalid event"))
                .when(processLikeNotificationUseCase)
                .execute(event);

        // When & Then
        assertThrows(InvalidEventException.class, () -> facade.processLikeEvent(jsonPayload));
    }

    @Test
    void testProcessLikeEvent_WithMissingUserId_Fails() throws Exception {
        // Given - Payload sin userId
        String jsonPayload = "{\"event\":\"LIKE_CREATED\",\"postId\":\"123\",\"totalLikes\":16}";

        when(objectMapper.readValue(jsonPayload, LikeCreatedEvent.class))
                .thenThrow(new com.fasterxml.jackson.databind.exc.MissingPropertyException(
                        null, LikeCreatedEvent.class, "userId", "userId is required"));

        // When & Then
        assertThrows(InvalidEventException.class, () -> facade.processLikeEvent(jsonPayload));
        verify(processLikeNotificationUseCase, never()).execute(any());
    }
}

