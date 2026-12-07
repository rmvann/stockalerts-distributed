package com.rv.stockalerts.evaluation.messaging;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.support.converter.MessageConverter;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class RabbitConfigTest {

    private final MessageConverter converter = new RabbitConfig().messageConverter();

    @Test
    void ruleChangedTypeIdMapsToLocalRecord() {
        Object event = converter.fromMessage(jsonMessage("rule.changed", """
                {"ruleId":1,"username":"alice","symbol":"AAPL","condition":"PRICE_BELOW","threshold":180.0,"status":"ACTIVE"}
                """));

        assertThat(event).isEqualTo(new RuleChangedEvent(1L, "alice", "AAPL", "PRICE_BELOW",
                new BigDecimal("180.0"), "ACTIVE"));
    }

    @Test
    void ruleDeletedTypeIdMapsToLocalRecord() {
        assertThat(converter.fromMessage(jsonMessage("rule.deleted", "{\"ruleId\":7}")))
                .isEqualTo(new RuleDeletedEvent(7L));
    }

    private static Message jsonMessage(String typeId, String json) {
        MessageProperties properties = new MessageProperties();
        properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        properties.setHeader("__TypeId__", typeId);
        return new Message(json.getBytes(), properties);
    }
}
