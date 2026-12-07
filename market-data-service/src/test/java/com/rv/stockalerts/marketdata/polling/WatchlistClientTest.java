package com.rv.stockalerts.marketdata.polling;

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
    void fetchActiveSymbolsReturnsSymbols() {
        server.expect(requestTo("http://watchlist/api/rules/active-symbols"))
                .andRespond(withSuccess("[\"AAPL\",\"MSFT\"]", MediaType.APPLICATION_JSON));

        assertThat(client.fetchActiveSymbols()).containsExactly("AAPL", "MSFT");
    }

    @Test
    void fetchActiveSymbolsThrowsWhenWatchlistFails() {
        server.expect(requestTo("http://watchlist/api/rules/active-symbols")).andRespond(withServerError());

        assertThatThrownBy(() -> client.fetchActiveSymbols()).isInstanceOf(RestClientException.class);
    }
}
