package com.redsocial.notification_service.entrypoint.controller;

import com.redsocial.notification_service.infrastructure.adapter.mqtt.MqttConnectionManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

/**
 * Indicador de salud personalizado para el Notification Service.
 * Se integra con Spring Boot Actuator para proporcionar estado detallado.
 *
 * NO expone endpoints REST, solo proporciona indicadores de salud,
 * ya que el servicio funciona como consumidor MQTT puro.
 *
 * Accesible en: http://localhost:8085/actuator/health
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class HealthController implements HealthIndicator {

    private final MqttConnectionManager mqttConnectionManager;

    /**
     * Proporciona información detallada de salud del servicio.
     * Se integra automáticamente con Spring Boot Actuator.
     *
     * Información incluida:
     * - Estado general del servicio
     * - Estado de conexión MQTT
     * - Información del broker configurado
     *
     * @return Health indicator con detalles del estado
     */
    @Override
    public Health health() {
        log.debug("Ejecutando health check");

        try {
            boolean mqttConnected = mqttConnectionManager.isConnected();

            if (mqttConnected) {
                return Health.up()
                        .withDetail("service", "notification-service")
                        .withDetail("description", "MQTT Consumer - Event Processing Service")
                        .withDetail("version", "1.0.0")
                        .withDetail("status", "operational")
                        .withDetail("mqtt_connection", "connected")
                        .withDetail("mqtt_broker", mqttConnectionManager.getBrokerUrl())
                        .withDetail("mqtt_client_id", mqttConnectionManager.getClientId())
                        .withDetail("mqtt_topic", mqttConnectionManager.getTopic())
                        .withDetail("mqtt_qos", mqttConnectionManager.getQos())
                        .build();
            } else {
                return Health.status("DEGRADED")
                        .withDetail("service", "notification-service")
                        .withDetail("status", "degraded")
                        .withDetail("mqtt_connection", "disconnected")
                        .withDetail("mqtt_broker", mqttConnectionManager.getBrokerUrl())
                        .withDetail("warning", "MQTT Broker connection not yet established")
                        .build();
            }

        } catch (Exception e) {
            log.error("Error en health check", e);
            return Health.down()
                    .withDetail("service", "notification-service")
                    .withDetail("status", "down")
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}

