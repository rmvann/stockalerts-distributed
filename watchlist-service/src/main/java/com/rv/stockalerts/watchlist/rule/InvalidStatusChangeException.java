package com.rv.stockalerts.watchlist.rule;

public class InvalidStatusChangeException extends RuntimeException {

    public InvalidStatusChangeException(Long id, RuleStatus from, RuleStatus to) {
        super("Rule " + id + " cannot change from " + from + " to " + to);
    }
}
