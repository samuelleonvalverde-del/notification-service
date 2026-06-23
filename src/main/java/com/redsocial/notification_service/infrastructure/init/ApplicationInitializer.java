package com.redsocial.notification_service.infrastructure.init;

import com.redsocial.notification_service.domain.port.EventConsumerPort;
import com.redsocial.notification_service.infrastructure.adapter.mqtt.MqttConnectionManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Inicializador de la aplicación.
 * Se ejecuta cuando Spring Boot ha completado la inicialización de todos los componentes.
 *
 * Responsabilidades:
 * 1. Inicializar la suscripción a eventos MQTT
 * 2. Marcar la conexión MQTT como activa
 * 3. Registrar información de inicialización exitosa
 * 4. Mostrar endpoints disponibles para monitoreo
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ApplicationInitializer {

    private final EventConsumerPort eventConsumerPort;
    private final MqttConnectionManager mqttConnectionManager;

    /**
     * Se ejecuta cuando Spring Boot ha completado la inicialización.
     * Inicia la suscripción a eventos MQTT y configura el estado de conexión.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void initializeApplication() {
        log.info("╔════════════════════════════════════════════════════════════╗");
        log.info("║     Notification Service - MQTT Consumer Initialization    ║");
        log.info("╚════════════════════════════════════════════════════════════╝");

        try {
            // Suscribirse a eventos MQTT
            eventConsumerPort.subscribeToEvents();

            // Marcar la conexión MQTT como establecida
            mqttConnectionManager.setConnected(true);

            log.info("✅ Notification Service inicializado correctamente");
            log.info("");
            log.info("Configuración:");
            log.info("  Broker MQTT: tcp://localhost:1883");
            log.info("  Tópico: social-network/likes");
            log.info("  Cliente ID: notification-service");
            log.info("  QoS: 1 (At Least Once)");
            log.info("");
            log.info("Endpoints de monitoreo disponibles:");
            log.info("  Health Check: http://localhost:8085/actuator/health");
            log.info("  Métricas: http://localhost:8085/actuator/metrics");
            log.info("  Prometheus: http://localhost:8085/actuator/prometheus");
            log.info("  Info: http://localhost:8085/actuator/info");
            log.info("");
            log.info("Descripción del servicio:");
            log.info("  - Consumidor MQTT puro");
            log.info("  - Sin endpoints REST");
            log.info("  - Auditoría mediante logs estructurados");
            log.info("  - Totalmente desacoplado de lógica de negocio del Like Service");
            log.info("");
            log.info("╔════════════════════════════════════════════════════════════╗");
            log.info("║           Escuchando eventos MQTT... ✓                     ║");
            log.info("╚════════════════════════════════════════════════════════════╝");

        } catch (Exception e) {
            log.error("Error al inicializar la aplicación", e);
            mqttConnectionManager.setConnected(false);
            throw new RuntimeException("Error al inicializar EventConsumerPort", e);
        }
    }
}

