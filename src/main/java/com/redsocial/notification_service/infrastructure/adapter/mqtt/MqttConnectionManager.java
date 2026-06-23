package com.redsocial.notification_service.infrastructure.adapter.mqtt;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Gestor centralizado de la conexión MQTT.
 * Responsable de mantener el estado de la conexión y proporcionar información de configuración.
 */
@Slf4j
@Component
public class MqttConnectionManager {

    @Getter
    @Value("${mqtt.broker.url:tcp://localhost:1883}")
    private String brokerUrl;

    @Getter
    @Value("${mqtt.broker.topic:events/likes}")
    private String topic;

    @Getter
    @Value("${mqtt.client.id:notification-service}")
    private String clientId;

    @Getter
    @Value("${mqtt.qos:1}")
    private int qos;

    private volatile boolean connected = false;

    /**
     * Marca la conexión como activa.
     */
    public void setConnected(boolean connected) {
        this.connected = connected;
        if (connected) {
            log.info("Conexión MQTT establecida al broker: {}", brokerUrl);
        } else {
            log.warn("Conexión MQTT perdida del broker: {}", brokerUrl);
        }
    }

    /**
     * Retorna el estado actual de la conexión.
     */
    public boolean isConnected() {
        return connected;
    }
}

