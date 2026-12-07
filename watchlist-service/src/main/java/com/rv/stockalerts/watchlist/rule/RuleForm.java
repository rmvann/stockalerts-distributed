package com.rv.stockalerts.watchlist.rule;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * Input for creating a rule, used by both the REST API and the web form.
 */
public record RuleForm(
        @NotBlank(message = "Username is required") String username,
        @NotBlank(message = "Symbol is required") String symbol,
        @NotNull(message = "Condition is required") Condition condition,
        @NotNull(message = "Threshold is required")
        @Positive(message = "Threshold must be greater than 0") BigDecimal threshold) {
}
