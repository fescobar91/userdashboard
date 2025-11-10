package com.francisco.userapi.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.kafka.core.KafkaTemplate;

@TestConfiguration
public class TestConfig {
    @MockBean
    private KafkaTemplate<String, String> kafkaTemplate;

    @Bean
    @Primary
    public KafkaTemplate<String, String> kafkaTemplate() {
        return kafkaTemplate;
    }
}