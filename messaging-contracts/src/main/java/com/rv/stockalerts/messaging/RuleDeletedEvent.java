package com.rv.stockalerts.messaging;

/**
 * Event {@code rule.deleted}. Published by the Watchlist Service, consumed by the Alert Evaluation Service.
 */
public record RuleDeletedEvent(Long ruleId) implements RuleEvent {
}
