package com.rv.stockalerts.watchlist.rule;

import com.rv.stockalerts.watchlist.messaging.RuleEventPublisher;
import com.rv.stockalerts.watchlist.notification.NotificationClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Runs the repository queries against a real PostgreSQL (Testcontainers).
 */
@SpringBootTest(properties = "spring.rabbitmq.listener.simple.auto-startup=false")
@Import(RuleRepositoryTest.Containers.class)
class RuleRepositoryTest {

    @Autowired
    private RuleRepository ruleRepository;

    @MockitoBean
    private RuleEventPublisher ruleEventPublisher;

    @MockitoBean
    private NotificationClient notificationClient;

    @BeforeEach
    void setUp() {
        ruleRepository.deleteAll();
        save("alice", "AAPL", RuleStatus.ACTIVE);
        save("bob", "AAPL", RuleStatus.ACTIVE);
        save("alice", "TSLA", RuleStatus.PAUSED);
        save("carol", "MSFT", RuleStatus.TRIGGERED);
        save("carol", "GOOG", RuleStatus.ACTIVE);
    }

    @Test
    void activeSymbolsAreDistinctAndOnlyFromActiveRules() {
        assertThat(ruleRepository.findActiveSymbols()).containsExactly("AAPL", "GOOG");
    }

    @Test
    void findByStatusReturnsOnlyThatStatus() {
        assertThat(ruleRepository.findByStatus(RuleStatus.ACTIVE)).hasSize(3);
        assertThat(ruleRepository.findByStatus(RuleStatus.PAUSED)).extracting(Rule::getSymbol).containsExactly("TSLA");
    }

    @Test
    void findByUsernameReturnsOnlyThatUsersRules() {
        assertThat(ruleRepository.findByUsernameOrderByCreatedAtDesc("alice"))
                .extracting(Rule::getSymbol).containsExactlyInAnyOrder("AAPL", "TSLA");
        assertThat(ruleRepository.findByUsernameOrderByCreatedAtDesc("nobody")).isEmpty();
    }

    private void save(String username, String symbol, RuleStatus status) {
        Rule rule = new Rule(username, symbol, Condition.PRICE_ABOVE, BigDecimal.TEN);
        ReflectionTestUtils.setField(rule, "status", status);
        ruleRepository.save(rule);
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class Containers {

        @Bean
        @ServiceConnection
        PostgreSQLContainer postgres() {
            return new PostgreSQLContainer("postgres:17-alpine");
        }
    }
}
