package com.rv.stockalerts.evaluation.rule;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;

/**
 * Calls the Watchlist Service's {@code GET /api/rules/active}.
 */
@Component
public class WatchlistClient {

    private final RestClient restClient;

    public WatchlistClient(RestClient watchlistRestClient) {
        this.restClient = watchlistRestClient;
    }

    /**
     * @throws org.springframework.web.client.RestClientException if the Watchlist Service cannot be reached
     */
    public List<Rule> fetchActiveRules() {
        List<RuleDto> rules = restClient.get()
                .uri("/api/rules/active")
                .retrieve()
                .body(new ParameterizedTypeReference<List<RuleDto>>() { });
        if (rules == null) {
            return List.of();
        }
        return rules.stream().map(RuleDto::toRule).toList();
    }

    /**
     * A rule as the Watchlist Service returns it.
     */
    record RuleDto(Long id, String username, String symbol, ConditionType condition,
                   BigDecimal threshold, RuleStatus status) {

        Rule toRule() {
            return new Rule(id, username, symbol, condition, threshold, status);
        }
    }
}
