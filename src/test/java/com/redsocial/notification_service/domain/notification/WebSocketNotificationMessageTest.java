package com.redsocial.notification_service.domain.notification;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitarios para WebSocketNotificationMessage.
 * Verifica que el builder construya correctamente el mensaje.
 */
class WebSocketNotificationMessageTest {

    @Test
    void testBuilder_ConstructsCompleteMessage() {
        // Given & When
        WebSocketNotificationMessage message = WebSocketNotificationMessage.builder()
                .notificationType("LIKE_UPDATE")
                .postId("123")
                .totalLikes(16)
                .timestamp(System.currentTimeMillis())
                .message("El post 123 ahora tiene 16 likes")
                .build();

        // Then
        assertNotNull(message);
        assertEquals("LIKE_UPDATE", message.getNotificationType());
        assertEquals("123", message.getPostId());
        assertEquals(16, message.getTotalLikes());
        assertEquals("El post 123 ahora tiene 16 likes", message.getMessage());
        assertNotNull(message.getTimestamp());
    }

    @Test
    void testBuilder_WithPartialFields_ConstructsMessage() {
        // Given & When
        WebSocketNotificationMessage message = WebSocketNotificationMessage.builder()
                .postId("456")
                .totalLikes(25)
                .build();

        // Then
        assertNotNull(message);
        assertNull(message.getNotificationType());
        assertEquals("456", message.getPostId());
        assertEquals(25, message.getTotalLikes());
        assertNull(message.getMessage());
    }

    @Test
    void testBuilder_EmptyBuilder_CreatesEmptyMessage() {
        // When
        WebSocketNotificationMessage message = WebSocketNotificationMessage.builder().build();

        // Then
        assertNotNull(message);
        assertNull(message.getNotificationType());
        assertNull(message.getPostId());
        assertNull(message.getTotalLikes());
        assertNull(message.getMessage());
    }
}

