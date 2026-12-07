package com.rv.stockalerts.evaluation.messaging;

/**
 * Event {@code rule.deleted}, published by the Watchlist Service.
 */
public record RuleDeletedEvent(Long ruleId) implements RuleEvent {
}
