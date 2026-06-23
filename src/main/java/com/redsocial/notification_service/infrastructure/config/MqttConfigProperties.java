package com.redsocial.notification_service.infrastructure.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Propiedades de configuración para MQTT.
 * Se carga desde application.properties mediante @ConfigurationProperties.
 *
 * Prefijo: "mqtt"
 *
 * Propiedades esperadas en application.properties:
 * - mqtt.broker-url (ej: tcp://localhost:1883)
 * - mqtt.topic (ej: social-network/likes)
 * - mqtt.client-id (ej: notification-service)
 * - mqtt.qos (ej: 1)
 * - mqtt.completion-timeout (ej: 5000)
 * - mqtt.clean-session (ej: true)
 * - mqtt.automatic-reconnect (ej: true)
 */
@Data
@Component
@ConfigurationProperties(prefix = "mqtt")
public class MqttConfigProperties {
    private String brokerUrl = "tcp://localhost:1883";
    private String topic = "events/likes";
    private String clientId = "notification-service";
    private int qos = 1;
    private long completionTimeout = 5000;
    private boolean cleanSession = true;
    private boolean automaticReconnect = true;
}

