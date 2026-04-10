package com.roomify.authentication_api.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.roomify.authentication_api.config.AppAuthProperties;
import com.roomify.authentication_api.event.AuthEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaAuthEventPublisher implements AuthEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaAuthEventPublisher.class);

    private final ObjectMapper objectMapper;
    private final AppAuthProperties appAuthProperties;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public KafkaAuthEventPublisher(
            ObjectMapper objectMapper,
            AppAuthProperties appAuthProperties,
            ObjectProvider<KafkaTemplate<String, String>> kafkaTemplateProvider
    ) {
        this.objectMapper = objectMapper;
        this.appAuthProperties = appAuthProperties;
        this.kafkaTemplate = kafkaTemplateProvider.getIfAvailable();
    }

    @Override
    public void publish(AuthEvent event) {
        if (kafkaTemplate == null) {
            log.debug("KafkaTemplate not configured. Skipping auth event {}", event.type());
            return;
        }
        try {
            String payload = objectMapper.writeValueAsString(event);
            String key = event.userId() == null ? "anonymous" : event.userId().toString();
            kafkaTemplate.send(appAuthProperties.getKafkaAuthTopic(), key, payload);
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize auth event {}", event.type(), e);
        } catch (Exception e) {
            log.warn("Failed to publish auth event {}", event.type(), e);
        }
    }
}
