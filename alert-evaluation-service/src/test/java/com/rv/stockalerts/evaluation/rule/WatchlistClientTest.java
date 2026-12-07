package com.rv.stockalerts.evaluation.rule;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class WatchlistClientTest {

    private MockRestServiceServer server;
    private WatchlistClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://watchlist");
        server = MockRestServiceServer.bindTo(builder).build();
        client = new WatchlistClient(builder.build());
    }

    @Test
    void fetchActiveRulesConvertsResponse() {
        server.expect(requestTo("http://watchlist/api/rules/active")).andRespond(withSuccess("""
                [{"id":1,"username":"alice","symbol":"AAPL","condition":"PRICE_BELOW","threshold":180.00,
                  "status":"ACTIVE","createdAt":"2026-12-07T10:00:00Z"}]
                """, MediaType.APPLICATION_JSON));

        var rules = client.fetchActiveRules();

        assertThat(rules).containsExactly(new Rule(1L, "alice", "AAPL", ConditionType.PRICE_BELOW,
                new java.math.BigDecimal("180.00"), RuleStatus.ACTIVE));
    }

    @Test
    void fetchActiveRulesThrowsWhenWatchlistFails() {
        server.expect(requestTo("http://watchlist/api/rules/active")).andRespond(withServerError());

        assertThatThrownBy(() -> client.fetchActiveRules()).isInstanceOf(RestClientException.class);
    }
}
