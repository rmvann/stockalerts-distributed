package com.rv.stockalerts.watchlist.messaging;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.support.converter.MessageConverter;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class RabbitConfigTest {

    private final MessageConverter converter = new RabbitConfig().messageConverter();

    @Test
    void ruleEventsUseRoutingKeyAsTypeId() {
        Message changed = converter.toMessage(
                new RuleChangedEvent(1L, "alice", "AAPL", "PRICE_BELOW", BigDecimal.TEN, "ACTIVE"), new MessageProperties());
        Message deleted = converter.toMessage(new RuleDeletedEvent(1L), new MessageProperties());

        assertThat(changed.getMessageProperties().getHeaders()).containsEntry("__TypeId__", "rule.changed");
        assertThat(deleted.getMessageProperties().getHeaders()).containsEntry("__TypeId__", "rule.deleted");
    }

    @Test
    void ruleChangedEventIsJson() {
        Message message = converter.toMessage(
                new RuleChangedEvent(1L, "alice", "AAPL", "PRICE_BELOW", BigDecimal.TEN, "ACTIVE"), new MessageProperties());

        assertThat(new String(message.getBody())).contains("\"symbol\":\"AAPL\"").contains("\"status\":\"ACTIVE\"");
    }
}
