package com.redsocial.notification_service.infrastructure.adapter.mqtt;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests de integración para el adaptador MQTT y el gestor de conexión.
 * Verifica la configuración correcta de conexión MQTT.
 */
@SpringBootTest
@ActiveProfiles("test")
class MqttConnectionManagerIntegrationTest {

    @Autowired
    private MqttConnectionManager mqttConnectionManager;

    @Test
    void testMqttConnectionManagerLoaded() {
        assertNotNull(mqttConnectionManager);
    }

    @Test
    void testMqttBrokerUrlConfigured() {
        assertNotNull(mqttConnectionManager.getBrokerUrl());
        assertTrue(mqttConnectionManager.getBrokerUrl().startsWith("tcp://"));
    }

    @Test
    void testMqttTopicConfigured() {
        assertNotNull(mqttConnectionManager.getTopic());
        assertEquals("events/likes", mqttConnectionManager.getTopic());
    }

    @Test
    void testMqttClientIdConfigured() {
        assertNotNull(mqttConnectionManager.getClientId());
        assertEquals("notification-service", mqttConnectionManager.getClientId());
    }

    @Test
    void testSetConnected_UpdatesConnectionStatus() {
        // Given
        assertFalse(mqttConnectionManager.isConnected());

        // When
        mqttConnectionManager.setConnected(true);

        // Then
        assertTrue(mqttConnectionManager.isConnected());

        // When
        mqttConnectionManager.setConnected(false);

        // Then
        assertFalse(mqttConnectionManager.isConnected());
    }

    @Test
    void testQosConfigured() {
        assertEquals(1, mqttConnectionManager.getQos());
    }
}

