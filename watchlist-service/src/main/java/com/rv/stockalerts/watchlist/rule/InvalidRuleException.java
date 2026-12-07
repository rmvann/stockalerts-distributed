package com.rv.stockalerts.watchlist.rule;

import java.util.List;

public class InvalidRuleException extends RuntimeException {

    private final List<String> errors;

    public InvalidRuleException(List<String> errors) {
        super(String.join(", ", errors));
        this.errors = List.copyOf(errors);
    }

    public List<String> getErrors() {
        return errors;
    }
}
