package com.rv.stockalerts.marketdata.finnhub;

import com.rv.stockalerts.marketdata.price.PriceClient;
import com.rv.stockalerts.marketdata.price.RetryingLoggingPriceClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Clock;
import java.time.Duration;

@Configuration
public class FinnhubConfig {

    private static final Logger log = LoggerFactory.getLogger(FinnhubConfig.class);

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public CallRateLimiter finnhubRateLimiter(@Value("${finnhub.max-calls-per-minute:55}") int maxCallsPerMinute,
                                              Clock clock) {
        return new CallRateLimiter(maxCallsPerMinute, Duration.ofMinutes(1), clock);
    }

    /**
     * The price client the rest of the service uses: the Finnhub adapter wrapped in the retry/logging decorator.
     * The API key comes only from the FINNHUB_API_KEY environment variable (NFR-4).
     */
    @Bean
    public PriceClient priceClient(RestClient.Builder builder,
                                   CallRateLimiter rateLimiter,
                                   Clock clock,
                                   @Value("${finnhub.base-url}") String baseUrl,
                                   @Value("${finnhub.api-key:}") String apiKey,
                                   @Value("${finnhub.timeout:5s}") Duration timeout,
                                   @Value("${finnhub.max-attempts:2}") int maxAttempts,
                                   @Value("${finnhub.retry-delay:1s}") Duration retryDelay) {
        if (apiKey.isBlank()) {
            log.warn("FINNHUB_API_KEY is not set: price requests will be rejected by Finnhub");
        }
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(timeout);
        requestFactory.setReadTimeout(timeout);
        RestClient restClient = builder.clone()
                .baseUrl(baseUrl)
                .defaultHeader("X-Finnhub-Token", apiKey)
                .requestFactory(requestFactory)
                .build();
        PriceClient finnhub = new FinnhubPriceClient(restClient, rateLimiter, clock);
        return new RetryingLoggingPriceClient(finnhub, maxAttempts, retryDelay);
    }
}
