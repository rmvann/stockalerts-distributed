package com.rv.stockalerts.evaluation;

import com.rv.stockalerts.evaluation.chain.EvaluationChainConfig;
import com.rv.stockalerts.evaluation.condition.ConditionStrategyFactory;
import com.rv.stockalerts.evaluation.messaging.AlertPublisher;
import com.rv.stockalerts.evaluation.messaging.AlertTriggeredEvent;
import com.rv.stockalerts.evaluation.rule.InMemoryRuleStore;
import com.rv.stockalerts.evaluation.rule.Rule;
import com.rv.stockalerts.evaluation.rule.RuleStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static com.rv.stockalerts.evaluation.TestData.NOW;
import static com.rv.stockalerts.evaluation.TestData.price;
import static com.rv.stockalerts.evaluation.TestData.rule;
import static com.rv.stockalerts.evaluation.rule.ConditionType.PRICE_ABOVE;
import static com.rv.stockalerts.evaluation.rule.ConditionType.PRICE_BELOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class EvaluationServiceTest {

    private final InMemoryRuleStore store = new InMemoryRuleStore();
    private final AlertPublisher publisher = mock(AlertPublisher.class);
    private final EvaluationService service = new EvaluationService(store,
            new EvaluationChainConfig().evaluationChain(new ConditionStrategyFactory()), publisher);

    @Test
    void triggersRuleAndPublishesAlert() {
        store.save(rule(1, "AAPL", PRICE_BELOW, "180.00", RuleStatus.ACTIVE));

        var alerts = service.evaluate(price("AAPL", "179.50", "181.00"));

        AlertTriggeredEvent expected = new AlertTriggeredEvent(1L, "alice", "AAPL", "PRICE_BELOW",
                new BigDecimal("180.00"), new BigDecimal("179.50"), NOW);
        assertThat(alerts).containsExactly(expected);
        verify(publisher).publish(expected);
        assertThat(store.findById(1L)).get().extracting(Rule::status).isEqualTo(RuleStatus.TRIGGERED);
    }

    @Test
    void ruleTriggersOnlyOnce() {
        store.save(rule(1, "AAPL", PRICE_BELOW, "180.00", RuleStatus.ACTIVE));

        service.evaluate(price("AAPL", "179.50", null));

        assertThat(service.evaluate(price("AAPL", "178.00", null))).isEmpty();
    }

    @Test
    void onlyRulesForTheSymbolWhoseConditionIsMetTrigger() {
        store.save(rule(1, "AAPL", PRICE_BELOW, "180", RuleStatus.ACTIVE));
        store.save(rule(2, "AAPL", PRICE_ABOVE, "200", RuleStatus.ACTIVE));
        store.save(rule(3, "MSFT", PRICE_BELOW, "500", RuleStatus.ACTIVE));

        var alerts = service.evaluate(price("AAPL", "170", null));

        assertThat(alerts).extracting(AlertTriggeredEvent::ruleId).containsExactly(1L);
        assertThat(store.findById(2L)).get().extracting(Rule::status).isEqualTo(RuleStatus.ACTIVE);
    }

    @Test
    void invalidPriceIsIgnored() {
        store.save(rule(1, "AAPL", PRICE_BELOW, "180", RuleStatus.ACTIVE));

        assertThat(service.evaluate(price("AAPL", "0", null))).isEmpty();
        verifyNoInteractions(publisher);
    }

    @Test
    void pausedRuleIsSkipped() {
        store.save(rule(1, "AAPL", PRICE_BELOW, "180", RuleStatus.PAUSED));

        assertThat(service.evaluate(price("AAPL", "175", null))).isEmpty();
        verifyNoInteractions(publisher);
    }

    @Test
    void rejectsUpdateWithoutSymbol() {
        assertThatThrownBy(() -> service.evaluate(price(null, "10", null))).isInstanceOf(IllegalArgumentException.class);
    }
}
