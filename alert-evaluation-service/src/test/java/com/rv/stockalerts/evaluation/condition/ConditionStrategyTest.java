package com.rv.stockalerts.evaluation.condition;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static com.rv.stockalerts.evaluation.TestData.price;
import static org.assertj.core.api.Assertions.assertThat;

class ConditionStrategyTest {

    private final ConditionStrategy above = new PriceAboveCondition();
    private final ConditionStrategy below = new PriceBelowCondition();
    private final ConditionStrategy percent = new PercentChangeCondition();

    @Test
    void priceAboveIsMetAtOrAboveThreshold() {
        assertThat(above.isMet(price("AAPL", "200.00", null), new BigDecimal("200"))).isTrue();
        assertThat(above.isMet(price("AAPL", "200.01", null), new BigDecimal("200"))).isTrue();
    }

    @Test
    void priceAboveIsNotMetBelowThreshold() {
        assertThat(above.isMet(price("AAPL", "199.99", null), new BigDecimal("200"))).isFalse();
    }

    @Test
    void priceBelowIsMetAtOrBelowThreshold() {
        assertThat(below.isMet(price("AAPL", "180.00", null), new BigDecimal("180"))).isTrue();
        assertThat(below.isMet(price("AAPL", "179.50", null), new BigDecimal("180"))).isTrue();
    }

    @Test
    void priceBelowIsNotMetAboveThreshold() {
        assertThat(below.isMet(price("AAPL", "180.01", null), new BigDecimal("180"))).isFalse();
    }

    @Test
    void percentChangeIsMetInEitherDirection() {
        assertThat(percent.isMet(price("AAPL", "102.00", "100.00"), new BigDecimal("2"))).isTrue();
        assertThat(percent.isMet(price("AAPL", "97.00", "100.00"), new BigDecimal("2"))).isTrue();
    }

    @Test
    void percentChangeIsNotMetForSmallMove() {
        assertThat(percent.isMet(price("AAPL", "101.99", "100.00"), new BigDecimal("2"))).isFalse();
    }

    @Test
    void percentChangeIsNotMetWithoutPreviousClose() {
        assertThat(percent.isMet(price("AAPL", "150.00", null), new BigDecimal("2"))).isFalse();
        assertThat(percent.isMet(price("AAPL", "150.00", "0"), new BigDecimal("2"))).isFalse();
    }
}
