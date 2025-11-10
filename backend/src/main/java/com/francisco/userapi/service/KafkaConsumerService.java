package com.francisco.userapi.service;

import java.time.LocalDateTime;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.francisco.userapi.model.UserAuditLog;
import com.francisco.userapi.repository.UserAuditLogRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class KafkaConsumerService {

    private final UserAuditLogRepository repository;
    private final ObjectMapper objectMapper;

    public KafkaConsumerService(UserAuditLogRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "user-events", groupId = "user-api-group")
    public void listenUserEvents(String message) {
        log.info("Received Kafka message: {}", message);

        try {
            // Parse JSON message to extract event details
            JsonNode jsonNode = objectMapper.readTree(message);
            
            String eventType = jsonNode.path("eventType").asText("USER_EVENT");
            Long userId = jsonNode.path("userId").asLong(0L);
            String actor = jsonNode.path("actor").asText("");
            String eventDetails = jsonNode.path("eventDetails").asText(message);
            String source = jsonNode.path("source").asText("");

            UserAuditLog logEntry = UserAuditLog.builder()
                    .eventType(eventType)
                    .userId(userId > 0 ? userId : null)
                    .actor(actor.isEmpty() ? null : actor)
                    .eventDetails(eventDetails)
                    .source(source.isEmpty() ? null : source)
                    .timestamp(LocalDateTime.now())
                    .payload(message)
                    .build();

            repository.save(logEntry);
            log.info("Saved Kafka event to DB successfully. EventType: {}, UserId: {}", eventType, userId);
            
        } catch (com.fasterxml.jackson.core.JsonProcessingException | IllegalArgumentException e) {
            log.error("Error processing Kafka message: {}", message, e);
            
            UserAuditLog fallbackEntry = UserAuditLog.builder()
                    .eventType("USER_EVENT")
                    .eventDetails("Error processing message: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .payload(message)
                    .build();
            
            repository.save(fallbackEntry);
        }
    }
}
