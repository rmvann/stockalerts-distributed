package com.rv.stockalerts.marketdata.polling;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * Calls the Watchlist Service's {@code GET /api/rules/active-symbols}.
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
    public List<String> fetchActiveSymbols() {
        List<String> symbols = restClient.get()
                .uri("/api/rules/active-symbols")
                .retrieve()
                .body(new ParameterizedTypeReference<List<String>>() { });
        return symbols == null ? List.of() : symbols;
    }
}
