package com.redsocial.notification_service.domain.port;

/**
 * Puerto de entrada - Define la interfaz para consumir eventos de MQTT.
 * Implementa el principio de Dependency Inversion (SOLID D).
 * Los detalles de cómo se consume (MQTT, Kafka, etc.) quedan en la infraestructura.
 */
public interface EventConsumerPort {
    /**
     * Suscribe a los eventos MQTT del tópico configurado.
     */
    void subscribeToEvents();

    /**
     * Retorna el estado de conexión del consumidor.
     */
    boolean isConnected();
}

