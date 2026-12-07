package com.rv.stockalerts.watchlist.rule;

public enum Condition {
    PRICE_ABOVE("price above"),
    PRICE_BELOW("price below"),
    PERCENT_CHANGE("percent change");

    private final String label;

    Condition(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
