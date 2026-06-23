package com.redsocial.notification_service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Aplicación principal del Notification Service.
 * Microservicio especializado en consumo de eventos MQTT.
 *
 * Arquitectura: Hexagonal (Ports & Adapters)
 * Responsabilidades:
 * - Consumir eventos MQTT del servicio de likes desde el broker configurable
 * - Procesar y validar eventos de acuerdo a reglas de negocio
 * - Registrar eventos en logs estructurados para auditoría y monitoreo
 * - Actuar como observador MQTT desacoplado de la lógica de likes
 * - Mantener desacoplamiento completo de la lógica de negocio del Like Service
 *
 * Puertos:
 * - IN: EventConsumerPort (consume eventos MQTT)
 * - OUT: Sink (solo registro/auditoría, sin endpoints REST)
 */
@Slf4j
@SpringBootApplication
public class NotificationServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(NotificationServiceApplication.class, args);
		log.info("========================================");
		log.info("Notification Service - MQTT Consumer");
		log.info("Versión: 1.0.0");
		log.info("Estado: INICIADO");
		log.info("========================================");
		log.info("Configuración:");
		log.info("  - Broker MQTT: tcp://localhost:1883");
		log.info("  - Tópico: social-network/likes");
		log.info("  - QoS: 1");
		log.info("  - Cliente ID: notification-service");
		log.info("========================================");
		log.info("Endpoints disponibles:");
		log.info("  - Health Check: http://localhost:8085/actuator/health");
		log.info("  - Metrics: http://localhost:8085/actuator/metrics");
		log.info("  - Prometheus: http://localhost:8085/actuator/prometheus");
		log.info("========================================");
	}

}
