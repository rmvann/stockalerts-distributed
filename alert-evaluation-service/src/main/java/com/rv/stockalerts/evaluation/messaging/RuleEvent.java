package com.rv.stockalerts.evaluation.messaging;

/**
 * The rule events this service listens to. Both arrive on one queue so they stay in order.
 */
public sealed interface RuleEvent permits RuleChangedEvent, RuleDeletedEvent {

    Long ruleId();
}
