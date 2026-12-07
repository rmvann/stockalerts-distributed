package com.rv.stockalerts.evaluation.chain;

import com.rv.stockalerts.evaluation.condition.ConditionStrategyFactory;
import com.rv.stockalerts.evaluation.messaging.PriceUpdatedEvent;
import com.rv.stockalerts.evaluation.rule.Rule;
import com.rv.stockalerts.evaluation.rule.RuleStatus;
import org.junit.jupiter.api.Test;

import static com.rv.stockalerts.evaluation.TestData.price;
import static com.rv.stockalerts.evaluation.TestData.rule;
import static com.rv.stockalerts.evaluation.rule.ConditionType.PRICE_BELOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

class EvaluationChainTest {

    private final EvaluationCheck chain = new EvaluationChainConfig().evaluationChain(new ConditionStrategyFactory());
    private final Rule activeRule = rule(1, "AAPL", PRICE_BELOW, "180", RuleStatus.ACTIVE);

    @Test
    void passesWhenPriceValidRuleActiveAndConditionMet() {
        assertThat(chain.passes(price("AAPL", "179.50", null), activeRule)).isTrue();
    }

    @Test
    void stopsOnMissingOrZeroPrice() {
        assertThat(chain.passes(price("AAPL", null, null), activeRule)).isFalse();
        assertThat(chain.passes(price("AAPL", "0", null), activeRule)).isFalse();
    }

    @Test
    void stopsOnPausedOrTriggeredRule() {
        assertThat(chain.passes(price("AAPL", "170", null), activeRule.withStatus(RuleStatus.PAUSED))).isFalse();
        assertThat(chain.passes(price("AAPL", "170", null), activeRule.withStatus(RuleStatus.TRIGGERED))).isFalse();
    }

    @Test
    void stopsWhenConditionNotMet() {
        assertThat(chain.passes(price("AAPL", "181", null), activeRule)).isFalse();
    }

    @Test
    void laterChecksAreNotCalledWhenEarlierCheckFails() {
        ConditionStrategyFactory factory = mock(ConditionStrategyFactory.class);
        EvaluationCheck first = new ValidPriceCheck();
        first.linkWith(new RuleActiveCheck()).linkWith(new ConditionMetCheck(factory));

        assertThat(first.passes(price("AAPL", "0", null), activeRule)).isFalse();
        verifyNoInteractions(factory);
    }

    @Test
    void singleCheckWithoutNextUsesOwnResult() {
        PriceUpdatedEvent valid = price("AAPL", "1", null);

        assertThat(new ValidPriceCheck().passes(valid, activeRule)).isTrue();
        assertThat(new RuleActiveCheck().passes(valid, activeRule)).isTrue();
    }
}
