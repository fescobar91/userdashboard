
package com.francisco.userapi.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.francisco.userapi.model.UserAuditLog;
import com.francisco.userapi.service.AuditLogService;

@Component
public class UserEventConsumer {
    
    private static final Logger logger = LoggerFactory.getLogger(UserEventConsumer.class);

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final AuditLogService auditLogService;

    public UserEventConsumer(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @KafkaListener(topics = "user-events", groupId = "user-api-group")
    @org.springframework.transaction.annotation.Transactional
    public void onMessage(String message) {
        try {
            logger.info("Received message: {}", message);
            JsonNode node = objectMapper.readTree(message);
            UserAuditLog log = new UserAuditLog();
            log.setEventType(node.path("eventType").asText(null));
            if (node.hasNonNull("userId")) {
                log.setUserId(node.get("userId").asLong());
            }
            log.setActor(node.path("actor").asText(null));
            log.setSource(node.path("source").asText("USER_API"));
            log.setPayload(message);
            log.setEventDetails(message);
            UserAuditLog savedLog = auditLogService.save(log);
            logger.info("Saved audit log: {}", savedLog);
        } catch (JsonProcessingException ex) {
            logger.error("Error parsing JSON message: {}. Error: {}", message, ex.getMessage(), ex);
        } catch (Exception ex) {
            logger.error("Error processing Kafka message: {}. Error: {}", message, ex.getMessage(), ex);
        }
    }
}
