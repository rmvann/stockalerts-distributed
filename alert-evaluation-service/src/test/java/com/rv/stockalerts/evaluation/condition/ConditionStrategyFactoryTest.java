package com.rv.stockalerts.evaluation.condition;

import com.rv.stockalerts.evaluation.rule.ConditionType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConditionStrategyFactoryTest {

    private final ConditionStrategyFactory factory = new ConditionStrategyFactory();

    @Test
    void returnsStrategyForEachConditionType() {
        assertThat(factory.forType(ConditionType.PRICE_ABOVE)).isInstanceOf(PriceAboveCondition.class);
        assertThat(factory.forType(ConditionType.PRICE_BELOW)).isInstanceOf(PriceBelowCondition.class);
        assertThat(factory.forType(ConditionType.PERCENT_CHANGE)).isInstanceOf(PercentChangeCondition.class);
    }

    @Test
    void rejectsMissingConditionType() {
        assertThatThrownBy(() -> factory.forType(null)).isInstanceOf(IllegalArgumentException.class);
    }
}
