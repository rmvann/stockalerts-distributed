package com.rv.stockalerts.watchlist.acceptance;

import com.rv.stockalerts.watchlist.messaging.RuleEventPublisher;
import com.rv.stockalerts.watchlist.notification.NotificationClient;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Full application against a real PostgreSQL (Testcontainers).
 * RabbitMQ and the Notification Service are replaced by mocks.
 */
@CucumberContextConfiguration
@SpringBootTest(properties = "spring.rabbitmq.listener.simple.auto-startup=false")
@AutoConfigureMockMvc
@Import(CucumberSpringConfiguration.Containers.class)
public class CucumberSpringConfiguration {

    @MockitoBean
    private RuleEventPublisher ruleEventPublisher;

    @MockitoBean
    private NotificationClient notificationClient;

    @TestConfiguration(proxyBeanMethods = false)
    static class Containers {

        @Bean
        @ServiceConnection
        PostgreSQLContainer postgres() {
            return new PostgreSQLContainer("postgres:17-alpine");
        }
    }
}
