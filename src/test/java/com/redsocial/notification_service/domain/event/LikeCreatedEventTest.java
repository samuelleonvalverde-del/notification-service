package com.redsocial.notification_service.domain.event;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitarios para LikeCreatedEvent.
 * Verifica que el builder construya correctamente el evento.
 */
class LikeCreatedEventTest {

    @Test
    void testBuilder_ConstructsCompleteEvent() {
        // Given
        String event = "LIKE_CREATED";
        String postId = "123";
        Integer totalLikes = 16;
        Long timestamp = System.currentTimeMillis();

        // When
        LikeCreatedEvent likeEvent = LikeCreatedEvent.builder()
                .event(event)
                .postId(postId)
                .totalLikes(totalLikes)
                .timestamp(timestamp)
                .build();

        // Then
        assertNotNull(likeEvent);
        assertEquals(event, likeEvent.getEvent());
        assertEquals(postId, likeEvent.getPostId());
        assertEquals(totalLikes, likeEvent.getTotalLikes());
        assertEquals(timestamp, likeEvent.getTimestamp());
    }

    @Test
    void testBuilder_WithPartialFields_ConstructsEvent() {
        // When
        LikeCreatedEvent likeEvent = LikeCreatedEvent.builder()
                .postId("456")
                .totalLikes(25)
                .build();

        // Then
        assertNotNull(likeEvent);
        assertNull(likeEvent.getEvent());
        assertEquals("456", likeEvent.getPostId());
        assertEquals(25, likeEvent.getTotalLikes());
        assertNull(likeEvent.getTimestamp());
    }

    @Test
    void testBuilder_EmptyBuilder_CreatesEmptyEvent() {
        // When
        LikeCreatedEvent likeEvent = LikeCreatedEvent.builder().build();

        // Then
        assertNotNull(likeEvent);
        assertNull(likeEvent.getEvent());
        assertNull(likeEvent.getPostId());
        assertNull(likeEvent.getTotalLikes());
        assertNull(likeEvent.getTimestamp());
    }

    @Test
    void testToBuilder_CopiesAllFields() {
        // Given
        LikeCreatedEvent original = LikeCreatedEvent.builder()
                .event("LIKE_CREATED")
                .postId("789")
                .totalLikes(30)
                .timestamp(System.currentTimeMillis())
                .build();

        // When
        LikeCreatedEvent copy = original.toBuilder().build();

        // Then
        assertEquals(original.getEvent(), copy.getEvent());
        assertEquals(original.getPostId(), copy.getPostId());
        assertEquals(original.getTotalLikes(), copy.getTotalLikes());
        assertEquals(original.getTimestamp(), copy.getTimestamp());
    }
}

