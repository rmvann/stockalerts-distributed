package com.rv.stockalerts.messaging;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.support.converter.MessageConverter;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class SharedMessagingConfigTest {

    private final SharedMessagingConfig config = new SharedMessagingConfig();
    private final MessageConverter converter = config.messageConverter();
    private final Instant time = Instant.parse("2026-12-07T15:00:00Z");

    @Test
    void exchangeIsTheStockAlertsTopicExchange() {
        assertThat(config.stockAlertsExchange().getName()).isEqualTo("stock-alerts");
        assertThat(config.stockAlertsExchange().getType()).isEqualTo("topic");
    }

    @Test
    void everyEventRoundTripsWithItsRoutingKeyAsTypeId() {
        assertRoundTrip(new RuleChangedEvent(1L, "alice", "AAPL", "PRICE_BELOW", new BigDecimal("180.00"), "ACTIVE"),
                "rule.changed");
        assertRoundTrip(new RuleDeletedEvent(1L), "rule.deleted");
        assertRoundTrip(new PriceUpdatedEvent("AAPL", new BigDecimal("179.50"), new BigDecimal("181.00"), time),
                "price.updated");
        assertRoundTrip(new AlertTriggeredEvent(1L, "alice", "AAPL", "PRICE_BELOW", new BigDecimal("180.00"),
                new BigDecimal("179.50"), time), "alert.triggered");
    }

    @Test
    void eventBodyIsPlainJson() {
        Message message = converter.toMessage(
                new RuleChangedEvent(1L, "alice", "AAPL", "PRICE_BELOW", BigDecimal.TEN, "ACTIVE"), new MessageProperties());

        assertThat(message.getMessageProperties().getContentType()).isEqualTo(MessageProperties.CONTENT_TYPE_JSON);
        assertThat(new String(message.getBody())).contains("\"symbol\":\"AAPL\"").contains("\"status\":\"ACTIVE\"");
    }

    @Test
    void unknownTypeIdIsNotConverted() {
        MessageProperties properties = new MessageProperties();
        properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        properties.setHeader("__TypeId__", "something.else");
        Message message = new Message("{}".getBytes(), properties);

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> converter.fromMessage(message))
                .isInstanceOf(RuntimeException.class);
    }

    private void assertRoundTrip(Object event, String expectedTypeId) {
        Message message = converter.toMessage(event, new MessageProperties());

        assertThat(message.getMessageProperties().getHeaders()).containsEntry("__TypeId__", expectedTypeId);
        assertThat(converter.fromMessage(message)).isEqualTo(event);
    }
}
