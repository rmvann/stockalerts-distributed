package com.rv.stockalerts.marketdata.finnhub;

import com.rv.stockalerts.marketdata.price.PriceClient;
import com.rv.stockalerts.marketdata.price.PriceFetchException;
import com.rv.stockalerts.marketdata.price.PriceTick;
import com.rv.stockalerts.marketdata.price.RateLimitExceededException;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Clock;
import java.time.Instant;
import java.util.Locale;

// PATTERN: Adapter — adapts Finnhub's /quote API and its JSON (c, pc, t) to the system's PriceClient / PriceTick, so nothing else depends on Finnhub's format
public class FinnhubPriceClient implements PriceClient {

    private final RestClient restClient;
    private final CallRateLimiter rateLimiter;
    private final Clock clock;

    /**
     * @param restClient a client whose base URL is Finnhub's API and which sends the API key header
     */
    public FinnhubPriceClient(RestClient restClient, CallRateLimiter rateLimiter, Clock clock) {
        this.restClient = restClient;
        this.rateLimiter = rateLimiter;
        this.clock = clock;
    }

    @Override
    public PriceTick fetchPrice(String symbol) {
        if (!rateLimiter.tryAcquire()) {
            throw new RateLimitExceededException("Finnhub call limit reached");
        }
        FinnhubQuote quote;
        try {
            quote = restClient.get()
                    .uri(uri -> uri.path("/quote").queryParam("symbol", symbol).build())
                    .retrieve()
                    .body(FinnhubQuote.class);
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode().isSameCodeAs(HttpStatus.TOO_MANY_REQUESTS)) {
                throw new RateLimitExceededException("Finnhub rate limit (HTTP 429)");
            }
            throw new PriceFetchException("Finnhub rejected the request: " + e.getStatusCode(), false, e);
        } catch (HttpServerErrorException | ResourceAccessException e) {
            throw new PriceFetchException("Finnhub unavailable: " + e.getMessage(), true, e);
        } catch (RestClientException e) {
            throw new PriceFetchException("Unexpected Finnhub response: " + e.getMessage(), false, e);
        }
        if (quote == null) {
            throw new PriceFetchException("Empty Finnhub response for " + symbol, false, null);
        }
        return toPriceTick(symbol, quote);
    }

    /**
     * Converts Finnhub's quote into a PriceTick. A missing time means "now".
     */
    PriceTick toPriceTick(String symbol, FinnhubQuote quote) {
        Instant timestamp = quote.t() != null && quote.t() > 0 ? Instant.ofEpochSecond(quote.t()) : clock.instant();
        return new PriceTick(symbol.toUpperCase(Locale.ROOT), quote.c(), quote.pc(), timestamp);
    }
}
