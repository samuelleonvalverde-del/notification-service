package com.redsocial.notification_service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.redsocial.notification_service.application.service.EventProcessingFacade;
import com.redsocial.notification_service.domain.event.LikeCreatedEvent;
import com.redsocial.notification_service.domain.port.NotificationPublisherPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Test de integración del flujo completo MQTT -> Procesamiento -> WebSocket.
 * Verifica que los eventos se procesan correctamente a través de todas las capas.
 */
@SpringBootTest
@ActiveProfiles("test")
class NotificationServiceIntegrationTest {

    @Autowired
    private EventProcessingFacade eventProcessingFacade;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private NotificationPublisherPort notificationPublisherPort;

    @BeforeEach
    void setUp() {
        reset(messagingTemplate);
    }

    @Test
    void testCompleteFlow_LikeEventProcessedAndPublished() throws Exception {
        // Given
        LikeCreatedEvent event = LikeCreatedEvent.builder()
                .event("LIKE_CREATED")
                .postId("post-001")
                .totalLikes(50)
                .timestamp(System.currentTimeMillis())
                .build();

        String eventJson = objectMapper.writeValueAsString(event);

        // When
        eventProcessingFacade.processLikeEvent(eventJson);

        // Then
        verify(messagingTemplate, times(1))
                .convertAndSend(
                        argThat(topic -> topic.contains("/topic/posts/post-001")),
                        argThat(message -> {
                            if (message instanceof com.redsocial.notification_service.domain.notification.WebSocketNotificationMessage) {
                                com.redsocial.notification_service.domain.notification.WebSocketNotificationMessage msg =
                                        (com.redsocial.notification_service.domain.notification.WebSocketNotificationMessage) message;
                                return "post-001".equals(msg.getPostId()) && msg.getTotalLikes() == 50;
                            }
                            return false;
                        })
                );
    }

    @Test
    void testApplicationContextLoads() {
        // Verifica que el contexto de la aplicación se carga correctamente
        assertNotNull(eventProcessingFacade);
        assertNotNull(objectMapper);
        assertNotNull(notificationPublisherPort);
    }

    @Test
    void testMultipleEvents_AllProcessedSuccessfully() throws Exception {
        // Given
        LikeCreatedEvent event1 = LikeCreatedEvent.builder()
                .event("LIKE_CREATED")
                .postId("post-001")
                .totalLikes(10)
                .build();

        LikeCreatedEvent event2 = LikeCreatedEvent.builder()
                .event("LIKE_CREATED")
                .postId("post-002")
                .totalLikes(20)
                .build();

        // When
        eventProcessingFacade.processLikeEvent(event1);
        eventProcessingFacade.processLikeEvent(event2);

        // Then
        verify(messagingTemplate, times(2)).convertAndSend(anyString(), any());
    }
}

