package com.redsocial.notification_service.infrastructure.adapter.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Tests unitarios para WebSocketNotificationPublisherAdapter.
 * Verifica que el adaptador publica correctamente las notificaciones a través de WebSocket.
 */
@ExtendWith(MockitoExtension.class)
class WebSocketNotificationPublisherAdapterTest {

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private WebSocketNotificationPublisherAdapter adapter;

    @BeforeEach
    void setUp() {
        // No necesita setup adicional porque Mockito lo maneja
    }

    @Test
    void testPublishNotification_WithValidData_SendsToMqttTemplate() {
        // Given
        String topic = "/topic/posts/123";
        WebSocketNotificationMessage notification = WebSocketNotificationMessage.builder()
                .notificationType("LIKE_UPDATE")
                .postId("123")
                .totalLikes(16)
                .timestamp(System.currentTimeMillis())
                .message("El post 123 ahora tiene 16 likes")
                .build();

        // When
        adapter.publishNotification(topic, notification);

        // Then
        ArgumentCaptor<String> topicCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<WebSocketNotificationMessage> messageCaptor = 
                ArgumentCaptor.forClass(WebSocketNotificationMessage.class);

        verify(messagingTemplate, times(1))
                .convertAndSend(topicCaptor.capture(), messageCaptor.capture());

        assertEquals(topic, topicCaptor.getValue());
        assertEquals(notification.getPostId(), messageCaptor.getValue().getPostId());
    }

    @Test
    void testPublishNotification_WhenTemplateThrowsException_ThrowsRuntimeException() {
        // Given
        String topic = "/topic/posts/123";
        WebSocketNotificationMessage notification = WebSocketNotificationMessage.builder()
                .notificationType("LIKE_UPDATE")
                .postId("123")
                .totalLikes(16)
                .build();

        doThrow(new RuntimeException("Template error"))
                .when(messagingTemplate)
                .convertAndSend(anyString(), any());

        // When & Then
        assertThrows(RuntimeException.class, () -> adapter.publishNotification(topic, notification));
    }

    @Test
    void testHasSubscribers_AlwaysReturnsTrue() {
        // Given
        String topic = "/topic/posts/123";

        // When
        boolean hasSubscribers = adapter.hasSubscribers(topic);

        // Then
        assertTrue(hasSubscribers);
    }

    @Test
    void testPublishNotification_WithMultipleTopics_SendsToCorrectTopics() {
        // Given
        String topic1 = "/topic/posts/123";
        String topic2 = "/topic/posts/456";
        WebSocketNotificationMessage notification1 = WebSocketNotificationMessage.builder()
                .notificationType("LIKE_UPDATE")
                .postId("123")
                .totalLikes(10)
                .build();
        WebSocketNotificationMessage notification2 = WebSocketNotificationMessage.builder()
                .notificationType("LIKE_UPDATE")
                .postId("456")
                .totalLikes(20)
                .build();

        // When
        adapter.publishNotification(topic1, notification1);
        adapter.publishNotification(topic2, notification2);

        // Then
        verify(messagingTemplate, times(2)).convertAndSend(anyString(), any());
    }
}

