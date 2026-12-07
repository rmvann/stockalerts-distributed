package com.rv.stockalerts.messaging;

/**
 * The rule events published by the Watchlist Service.
 */
public sealed interface RuleEvent permits RuleChangedEvent, RuleDeletedEvent {

    Long ruleId();
}
