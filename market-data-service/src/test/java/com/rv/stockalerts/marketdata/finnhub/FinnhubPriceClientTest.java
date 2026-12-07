package com.rv.stockalerts.marketdata.finnhub;

import com.rv.stockalerts.marketdata.price.PriceFetchException;
import com.rv.stockalerts.marketdata.price.PriceTick;
import com.rv.stockalerts.marketdata.price.RateLimitExceededException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.ExpectedCount.never;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class FinnhubPriceClientTest {

    private static final String QUOTE_URL = "https://finnhub.test/api/v1/quote?symbol=AAPL";

    private final MutableClock clock = new MutableClock(Instant.parse("2026-12-07T15:00:00Z"));
    private MockRestServiceServer server;
    private FinnhubPriceClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("https://finnhub.test/api/v1")
                .defaultHeader("X-Finnhub-Token", "test-key");
        server = MockRestServiceServer.bindTo(builder).build();
        client = new FinnhubPriceClient(builder.build(), new CallRateLimiter(10, Duration.ofMinutes(1), clock), clock);
    }

    @Test
    void adaptsFinnhubQuoteToPriceTick() {
        server.expect(requestTo(QUOTE_URL))
                .andExpect(header("X-Finnhub-Token", "test-key"))
                .andRespond(withSuccess("""
                        {"c":179.5,"d":-1.5,"dp":-0.83,"h":181,"l":179,"o":180,"pc":181.0,"t":1765119600}
                        """, MediaType.APPLICATION_JSON));

        PriceTick tick = client.fetchPrice("AAPL");

        assertThat(tick.symbol()).isEqualTo("AAPL");
        assertThat(tick.price()).isEqualByComparingTo("179.5");
        assertThat(tick.previousClose()).isEqualByComparingTo("181.0");
        assertThat(tick.timestamp()).isEqualTo(Instant.ofEpochSecond(1765119600));
    }

    @Test
    void missingTimeUsesNow() {
        PriceTick tick = client.toPriceTick("aapl", new FinnhubQuote(BigDecimal.TEN, BigDecimal.ONE, 0L));

        assertThat(tick.symbol()).isEqualTo("AAPL");
        assertThat(tick.timestamp()).isEqualTo(clock.instant());
    }

    @Test
    void http429IsRateLimit() {
        server.expect(requestTo(QUOTE_URL)).andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));

        assertThatThrownBy(() -> client.fetchPrice("AAPL")).isInstanceOf(RateLimitExceededException.class);
    }

    @Test
    void serverErrorIsRetryable() {
        server.expect(requestTo(QUOTE_URL)).andRespond(withServerError());

        assertThatThrownBy(() -> client.fetchPrice("AAPL"))
                .isInstanceOfSatisfying(PriceFetchException.class, e -> assertThat(e.isRetryable()).isTrue());
    }

    @Test
    void unauthorizedIsNotRetryable() {
        server.expect(requestTo(QUOTE_URL)).andRespond(withStatus(HttpStatus.UNAUTHORIZED));

        assertThatThrownBy(() -> client.fetchPrice("AAPL"))
                .isInstanceOfSatisfying(PriceFetchException.class, e -> assertThat(e.isRetryable()).isFalse());
    }

    @Test
    void noCallIsMadeWhenLimitIsReached() {
        RestClient.Builder builder = RestClient.builder().baseUrl("https://finnhub.test/api/v1");
        MockRestServiceServer limitedServer = MockRestServiceServer.bindTo(builder).build();
        limitedServer.expect(never(), requestTo(QUOTE_URL));
        FinnhubPriceClient limited = new FinnhubPriceClient(builder.build(),
                new CallRateLimiter(0, Duration.ofMinutes(1), clock), clock);

        assertThatThrownBy(() -> limited.fetchPrice("AAPL")).isInstanceOf(RateLimitExceededException.class);
        limitedServer.verify();
    }
}
