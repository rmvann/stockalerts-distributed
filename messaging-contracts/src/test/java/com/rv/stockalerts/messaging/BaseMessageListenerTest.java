package com.rv.stockalerts.messaging;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BaseMessageListenerTest {

    private final List<String> handled = new ArrayList<>();

    private final BaseMessageListener<String> listener = new BaseMessageListener<>() {
        @Override
        protected void handle(String message) {
            if (message.equals("bad")) {
                throw new IllegalStateException("cannot handle");
            }
            handled.add(message);
        }
    };

    @Test
    void processPassesMessageToHandle() {
        listener.process("hello");

        assertThat(handled).containsExactly("hello");
    }

    @Test
    void processRejectsMessageWithoutRequeueWhenHandleFails() {
        assertThatThrownBy(() -> listener.process("bad"))
                .isInstanceOf(AmqpRejectAndDontRequeueException.class)
                .hasCauseInstanceOf(IllegalStateException.class);
        assertThat(handled).isEmpty();
    }
}
