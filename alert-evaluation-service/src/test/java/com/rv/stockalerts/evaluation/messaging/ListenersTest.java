package com.rv.stockalerts.evaluation.messaging;

import com.rv.stockalerts.evaluation.EvaluationService;
import com.rv.stockalerts.evaluation.rule.ConditionType;
import com.rv.stockalerts.evaluation.rule.InMemoryRuleStore;
import com.rv.stockalerts.evaluation.rule.Rule;
import com.rv.stockalerts.evaluation.rule.RuleStatus;
import com.rv.stockalerts.messaging.PriceUpdatedEvent;
import com.rv.stockalerts.messaging.RuleChangedEvent;
import com.rv.stockalerts.messaging.RuleDeletedEvent;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;

import java.math.BigDecimal;

import static com.rv.stockalerts.evaluation.TestData.price;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ListenersTest {

    private final InMemoryRuleStore store = new InMemoryRuleStore();
    private final RuleEventListener ruleListener = new RuleEventListener(store);
    private final EvaluationService evaluationService = mock(EvaluationService.class);
    private final PriceUpdatedListener priceListener = new PriceUpdatedListener(evaluationService);

    @Test
    void ruleChangedStoresRule() {
        ruleListener.onRuleChanged(new RuleChangedEvent(1L, "alice", "AAPL", "PRICE_BELOW", BigDecimal.TEN, "PAUSED"));

        assertThat(store.findById(1L)).contains(
                new Rule(1L, "alice", "AAPL", ConditionType.PRICE_BELOW, BigDecimal.TEN, RuleStatus.PAUSED));
    }

    @Test
    void ruleChangedWithUnknownConditionIsRejected() {
        assertThatThrownBy(() -> ruleListener.onRuleChanged(
                new RuleChangedEvent(1L, "alice", "AAPL", "SIDEWAYS", BigDecimal.TEN, "ACTIVE")))
                .isInstanceOf(AmqpRejectAndDontRequeueException.class);
        assertThat(store.size()).isZero();
    }

    @Test
    void ruleDeletedRemovesRule() {
        ruleListener.onRuleChanged(new RuleChangedEvent(1L, "alice", "AAPL", "PRICE_BELOW", BigDecimal.TEN, "ACTIVE"));

        ruleListener.onRuleDeleted(new RuleDeletedEvent(1L));

        assertThat(store.findById(1L)).isEmpty();
    }

    @Test
    void priceUpdatedIsEvaluated() {
        PriceUpdatedEvent event = price("AAPL", "10", null);

        priceListener.receive(event);

        verify(evaluationService).evaluate(event);
    }

    @Test
    void priceUpdatedFailureIsRejected() {
        PriceUpdatedEvent event = price(null, "10", null);
        when(evaluationService.evaluate(event)).thenThrow(new IllegalArgumentException("no symbol"));

        assertThatThrownBy(() -> priceListener.receive(event)).isInstanceOf(AmqpRejectAndDontRequeueException.class);
    }
}
