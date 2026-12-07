package com.rv.stockalerts.watchlist.rule;

public class RuleNotFoundException extends RuntimeException {

    public RuleNotFoundException(Long id) {
        super("Rule " + id + " not found");
    }
}
