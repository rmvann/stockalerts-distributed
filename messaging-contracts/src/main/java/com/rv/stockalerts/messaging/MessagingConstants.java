package com.rv.stockalerts.messaging;

/**
 * The exchange and routing keys every service uses (see docs/04-architecture.md).
 */
public final class MessagingConstants {

    public static final String EXCHANGE = "stock-alerts";

    public static final String RULE_CHANGED = "rule.changed";
    public static final String RULE_DELETED = "rule.deleted";
    public static final String PRICE_UPDATED = "price.updated";
    public static final String ALERT_TRIGGERED = "alert.triggered";

    /**
     * Matches both rule events, so one queue receives them in order.
     */
    public static final String ALL_RULE_EVENTS = "rule.*";

    private MessagingConstants() {
    }
}
