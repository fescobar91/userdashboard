package com.francisco.userapi.kafka;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.ActiveProfiles;

import com.francisco.userapi.config.KafkaTestConfig;
import com.francisco.userapi.model.UserAuditLog;
import com.francisco.userapi.repository.UserAuditLogRepository;
import com.francisco.userapi.service.KafkaProducerService;

    @SpringBootTest(properties = {
    "spring.main.allow-bean-definition-overriding=true",
    "spring.kafka.consumer.bootstrap-servers=${spring.embedded.kafka.brokers}",
    "spring.kafka.producer.bootstrap-servers=${spring.embedded.kafka.brokers}",
    "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
    "spring.kafka.consumer.group-id=user-api-group",
    "spring.kafka.consumer.auto-offset-reset=earliest",
    "spring.kafka.consumer.enable-auto-commit=false",
    "spring.kafka.consumer.max.poll.records=1",
    "spring.kafka.consumer.fetch.max.wait.ms=100",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.show-sql=true",
    "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
    "spring.datasource.username=sa",
    "spring.datasource.password=password",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "logging.level.org.apache.zookeeper=WARN",
    "logging.level.org.apache.kafka=WARN",
    "logging.level.kafka=WARN"
})
@EmbeddedKafka(topics = { "user-events" }, partitions = 2)
@Import(KafkaTestConfig.class)
@ActiveProfiles("test")
@org.springframework.transaction.annotation.Transactional
class KafkaIntegrationTest {

    static {
        // Configure temp directory for Windows
        System.setProperty("kafka.logs.dir", "target/kafka-logs");
        System.setProperty("zookeeper.data.dir", "target/zookeeper-data");
    }

    @Autowired
    private KafkaProducerService kafkaProducerService;

    @Autowired
    private UserAuditLogRepository userAuditLogRepository;

    @Test
    void shouldSendAndConsumeKafkaMessage() throws Exception {
        // Given
        Long userId = 10L;
        String testEmail = "test@example.com";
        String message = String.format(
            "{\"eventType\":\"USER_CREATED\",\"userId\":%d,\"actor\":\"%s\",\"source\":\"TEST\",\"eventDetails\":\"User created with ID: %d\"}",
            userId, testEmail, userId
        );

        // Cleanup first
        userAuditLogRepository.deleteAll();

        // When
        kafkaProducerService.sendMessage("user-events", message);
        
        // Then
        await()
            .atMost(10, TimeUnit.SECONDS)
            .pollInterval(100, TimeUnit.MILLISECONDS)
            .untilAsserted(() -> {
                List<UserAuditLog> logs = userAuditLogRepository.findAll();
                assertThat(logs).hasSize(1);
                UserAuditLog log = logs.get(0);
                assertThat(log.getEventType()).isEqualTo("USER_CREATED");
                assertThat(log.getUserId()).isEqualTo(userId);
                assertThat(log.getActor()).isEqualTo(testEmail);
                assertThat(log.getPayload()).isNotNull();
                assertThat(log.getEventDetails()).contains("User created with ID: " + userId);
            });
    }
}
