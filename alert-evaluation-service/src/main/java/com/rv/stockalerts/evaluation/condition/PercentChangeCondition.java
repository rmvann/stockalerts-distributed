package com.rv.stockalerts.evaluation.condition;

import com.rv.stockalerts.evaluation.messaging.PriceUpdatedEvent;

import java.math.BigDecimal;
import java.math.MathContext;

/**
 * Met when the price has moved at least {@code threshold} percent from the previous close, in either direction.
 * Never met when the previous close is unknown.
 */
public class PercentChangeCondition implements ConditionStrategy {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    @Override
    public boolean isMet(PriceUpdatedEvent price, BigDecimal threshold) {
        BigDecimal previousClose = price.previousClose();
        if (previousClose == null || previousClose.signum() <= 0) {
            return false;
        }
        BigDecimal percentChange = price.price().subtract(previousClose)
                .abs()
                .multiply(HUNDRED)
                .divide(previousClose, MathContext.DECIMAL64);
        return percentChange.compareTo(threshold) >= 0;
    }
}
