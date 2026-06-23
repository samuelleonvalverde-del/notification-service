package com.redsocial.notification_service.infrastructure.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.core.MessageProducer;
import org.springframework.integration.mqtt.core.DefaultMqttPahoClientFactory;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.integration.mqtt.support.DefaultPahoMessageConverter;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHandler;
import org.springframework.messaging.MessagingException;

/**
 * Configuración de Spring Integration para MQTT.
 * Encapsula toda la lógica de conexión al broker MQTT y enrutamiento de mensajes.
 *
 * Arquitectura de flujo de mensajes:
 * MQTT Broker → MqttPahoMessageDrivenChannelAdapter → mqttInputChannel → MqttEventConsumerAdapter
 *
 * Componentes:
 * 1. mqttClientFactory: Factory de clientes MQTT Paho con configuración del broker
 * 2. mqttInputChannel: Canal DirectChannel que recibe mensajes del adaptador MQTT
 * 3. inbound: Adaptador entrada MQTT que se conecta al broker y consume mensajes
 * 4. mqttErrorChannel: Canal para errores del sistema de integración
 * 5. mqttErrorHandler: Manejador centralizado de errores
 *
 * Implementa inyección de dependencias explícita para máxima flexibilidad y testabilidad.
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class MqttIntegrationConfiguration {

    private final MqttConfigProperties mqttConfigProperties;

    /**
     * Factory para crear clientes MQTT Paho.
     * Configura el cliente MQTT con los parámetros del broker y opciones de conexión.
     *
     * @return MqttPahoClientFactory configurado
     */
    @Bean
    public MqttPahoClientFactory mqttClientFactory() {
        log.debug("Inicializando factory de clientes MQTT Paho");

        DefaultMqttPahoClientFactory factory = new DefaultMqttPahoClientFactory();

        // Configurar opciones de conexión MQTT
        MqttConnectOptions connectOptions = new MqttConnectOptions();
        connectOptions.setCleanSession(mqttConfigProperties.isCleanSession());
        connectOptions.setAutomaticReconnect(mqttConfigProperties.isAutomaticReconnect());

        factory.setConnectionOptions(connectOptions);

        log.info("✓ MqttPahoClientFactory configurado - Broker: {}",
                mqttConfigProperties.getBrokerUrl());

        return factory;
    }

    /**
     * Canal de entrada para mensajes MQTT.
     * Utiliza DirectChannel para procesamiento síncrono evitando colas innecesarias.
     *
     * @return MessageChannel mqttInputChannel
     */
    @Bean
    public MessageChannel mqttInputChannel() {
        return new DirectChannel();
    }

    /**
     * Adaptador productor de mensajes MQTT - Suscriptor del broker MQTT.
     * Este bean actúa como un observador del broker MQTT siguiendo el patrón Observer.
     *
     * Responsabilidades:
     * 1. Establecer conexión con el broker MQTT
     * 2. Suscribirse al tópico configurado (social-network/likes)
     * 3. Recibir mensajes del broker
     * 4. Convertirlos a formato de Spring Integration
     * 5. Enrutarlos al canal mqttInputChannel
     *
     * @param clientFactory Factory de clientes MQTT
     * @return MessageProducer (MqttPahoMessageDrivenChannelAdapter)
     */
    @Bean
    public MessageProducer inbound(MqttPahoClientFactory clientFactory) {
        log.debug("Inicializando adaptador MQTT de entrada");

        MqttPahoMessageDrivenChannelAdapter adapter =
                new MqttPahoMessageDrivenChannelAdapter(
                        mqttConfigProperties.getBrokerUrl(),
                        mqttConfigProperties.getClientId(),
                        clientFactory,
                        mqttConfigProperties.getTopic()
                );

        adapter.setCompletionTimeout(mqttConfigProperties.getCompletionTimeout());
        adapter.setConverter(new DefaultPahoMessageConverter());
        adapter.setQos(mqttConfigProperties.getQos());
        adapter.setOutputChannel(mqttInputChannel());

        log.info("✓ Adaptador MQTT configurado:");
        log.info("  - Broker URL: {}", mqttConfigProperties.getBrokerUrl());
        log.info("  - Cliente ID: {}", mqttConfigProperties.getClientId());
        log.info("  - Tópico: {}", mqttConfigProperties.getTopic());
        log.info("  - QoS: {}", mqttConfigProperties.getQos());
        log.info("  - Clean Session: {}", mqttConfigProperties.isCleanSession());
        log.info("  - Auto Reconnect: {}", mqttConfigProperties.isAutomaticReconnect());

        return adapter;
    }

    /**
     * Handler centralizado de errores para el canal MQTT.
     * Captura y registra errores que ocurren en el procesamiento de mensajes MQTT.
     *
     * @return MessageHandler que procesa mensajes de error
     */
    @Bean
    @ServiceActivator(inputChannel = "mqttErrorChannel")
    public MessageHandler mqttErrorHandler() {
        return message -> {
            log.error("✗ Error detectado en canal MQTT");
            log.error("  Payload: {}", message.getPayload());

            if (message.getPayload() instanceof MessagingException) {
                MessagingException e = (MessagingException) message.getPayload();
                log.error("  Detalles del error: {}", e.getMessage(), e);
            }
        };
    }
}

