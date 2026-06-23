package com.redsocial.notification_service.domain.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Evento de dominio que representa cuando se crea un like.
 * Este evento es publicado por el servicio de likes y consumido por el servicio de notificaciones.
 *
 * Estructura del evento MQTT esperada:
 * {
 *   "event": "LIKE_CREATED",
 *   "postId": "123",
 *   "userId": "456",
 *   "totalLikes": 16
 * }
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LikeCreatedEvent {
    private UUID likeId;
    private UUID userId;
    private UUID postId;
    private Long totalLikes;
    private Instant createdAt;
    private String eventType;
    private Instant eventTimestamp;
}

