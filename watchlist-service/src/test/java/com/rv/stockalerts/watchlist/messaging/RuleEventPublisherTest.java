package com.rv.stockalerts.watchlist.messaging;

import com.rv.stockalerts.messaging.RuleChangedEvent;
import com.rv.stockalerts.messaging.RuleDeletedEvent;
import com.rv.stockalerts.watchlist.rule.RuleStatus;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.math.BigDecimal;

import static com.rv.stockalerts.watchlist.rule.TestRules.rule;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class RuleEventPublisherTest {

    private final RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
    private final RuleEventPublisher publisher = new RuleEventPublisher(rabbitTemplate);

    @Test
    void publishRuleChangedSendsEventWithRuleData() {
        publisher.publishRuleChanged(rule(1L, "alice", "AAPL", RuleStatus.PAUSED));

        verify(rabbitTemplate).convertAndSend("stock-alerts", "rule.changed",
                new RuleChangedEvent(1L, "alice", "AAPL", "PRICE_BELOW", new BigDecimal("180.00"), "PAUSED"));
    }

    @Test
    void publishRuleDeletedSendsEvent() {
        publisher.publishRuleDeleted(4L);

        verify(rabbitTemplate).convertAndSend("stock-alerts", "rule.deleted", new RuleDeletedEvent(4L));
    }

    @Test
    void publishFailurePropagates() {
        doThrow(new AmqpException("broker down")).when(rabbitTemplate)
                .convertAndSend(anyString(), anyString(), any(Object.class));

        assertThatThrownBy(() -> publisher.publishRuleDeleted(4L)).isInstanceOf(AmqpException.class);
    }
}
