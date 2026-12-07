package com.rv.stockalerts.watchlist.messaging;

import com.rv.stockalerts.messaging.AlertTriggeredEvent;
import com.rv.stockalerts.watchlist.rule.RuleService;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AlertTriggeredListenerTest {

    private final RuleService ruleService = mock(RuleService.class);
    private final AlertTriggeredListener listener = new AlertTriggeredListener(ruleService);
    private final AlertTriggeredEvent event = new AlertTriggeredEvent(3L, "alice", "AAPL", "PRICE_BELOW",
            BigDecimal.TEN, BigDecimal.ONE, Instant.now());

    @Test
    void receiveMarksRuleTriggered() {
        listener.receive(event);

        verify(ruleService).markTriggered(3L);
    }

    @Test
    void receiveRejectsMessageWhenHandlingFails() {
        when(ruleService.markTriggered(3L)).thenThrow(new IllegalStateException("db down"));

        assertThatThrownBy(() -> listener.receive(event)).isInstanceOf(AmqpRejectAndDontRequeueException.class);
    }
}
