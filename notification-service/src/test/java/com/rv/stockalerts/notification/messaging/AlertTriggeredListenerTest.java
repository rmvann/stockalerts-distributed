package com.rv.stockalerts.notification.messaging;

import com.rv.stockalerts.messaging.AlertTriggeredEvent;
import com.rv.stockalerts.notification.alert.AlertService;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AlertTriggeredListenerTest {

    private final AlertService alertService = mock(AlertService.class);
    private final AlertTriggeredListener listener = new AlertTriggeredListener(alertService);
    private final AlertTriggeredEvent event = new AlertTriggeredEvent(1L, "alice", "AAPL", "PRICE_BELOW",
            BigDecimal.TEN, BigDecimal.ONE, Instant.now());

    @Test
    void receiveStoresTheAlert() {
        listener.receive(event);

        verify(alertService).store(event);
    }

    @Test
    void receiveRejectsMessageWhenStoringFails() {
        when(alertService.store(event)).thenThrow(new IllegalArgumentException("bad"));

        assertThatThrownBy(() -> listener.receive(event)).isInstanceOf(AmqpRejectAndDontRequeueException.class);
    }
}
