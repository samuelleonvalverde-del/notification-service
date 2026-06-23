package com.redsocial.notification_service.infrastructure.adapter.mqtt;

import com.redsocial.notification_service.application.service.EventProcessingFacade;
import com.redsocial.notification_service.domain.port.EventConsumerPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Service;

/**
 * Adaptador MQTT - Implementación del puerto EventConsumerPort.
 * Actúa como observador de eventos del broker MQTT.
 *
 * Patrón: Adapter Pattern + Observer Pattern
 * - Adapter Pattern: Adapta el broker MQTT a la interfaz del dominio (EventConsumerPort)
 * - Observer Pattern: Observa eventos MQTT y los delega a procesadores
 *
 * Responsabilidades:
 * - Consumir mensajes del canal MQTT (mqttInputChannel)
 * - Deserializar y validar los payloads JSON
 * - Delegar al caso de uso ProcessLikeNotificationUseCase mediante la Façade
 * - Manejar errores sin desconectar del broker
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MqttEventConsumerAdapter implements EventConsumerPort {

    private final EventProcessingFacade eventProcessingFacade;
    private final MqttConnectionManager mqttConnectionManager;

    /**
     * Se suscribe a los eventos MQTT del tópico configurado.
     * Este método se invoca durante la inicialización de la aplicación.
     * La suscripción real se maneja automáticamente a través de Spring Integration.
     */
    @Override
    public void subscribeToEvents() {
        log.info("✓ Adaptador MQTT inicializado - Suscrito a eventos MQTT");
    }

    /**
     * Retorna el estado actual de la conexión con el broker MQTT.
     *
     * @return true si está conectado al broker, false en caso contrario
     */
    @Override
    public boolean isConnected() {
        return mqttConnectionManager.isConnected();
    }

    /**
     * Handler que procesa los mensajes MQTT recibidos.
     * Implementa el patrón Observer: observa eventos del canal MQTT de Spring Integration.
     *
     * Flujo:
     * 1. Se recibe un mensaje del broker MQTT
     * 2. Spring Integration lo coloca en mqttInputChannel
     * 3. Este handler es invocado automáticamente
     * 4. Extrae el payload (JSON)
     * 5. Delega a la Façade para procesamiento
     *
     * @param message El mensaje recibido del broker MQTT
     */
    @ServiceActivator(inputChannel = "mqttInputChannel")
    public void handleMqttMessage(Message<?> message) {
        try {
            String payload = (String) message.getPayload();

            log.debug("░ Mensaje MQTT recibido en el adaptador - Tamaño: {} bytes",
                    payload.length());
            log.trace("  Payload completo: {}", payload);

            // Delegar el procesamiento a la façade (orquestación)
            eventProcessingFacade.processLikeEvent(payload);

            log.debug("✓ Mensaje MQTT procesado exitosamente por la Façade");

        } catch (ClassCastException e) {
            log.error("✗ Error: El payload del mensaje no es un String", e);
        } catch (Exception e) {
            log.error("✗ Error al procesar mensaje MQTT: {}", e.getMessage(), e);
            // NO relanzamos la excepción para evitar que Spring Integration desconecte el adaptador
            // El broker intentará reenviar el mensaje según la política de QoS configurada
        }
    }
}

