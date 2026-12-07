package com.rv.stockalerts.marketdata.price;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RetryingLoggingPriceClientTest {

    private final PriceClient delegate = mock(PriceClient.class);
    private final RetryingLoggingPriceClient client = new RetryingLoggingPriceClient(delegate, 2, Duration.ZERO);
    private final PriceTick tick = new PriceTick("AAPL", BigDecimal.TEN, BigDecimal.ONE, Instant.now());

    @Test
    void returnsPriceFromWrappedClient() {
        when(delegate.fetchPrice("AAPL")).thenReturn(tick);

        assertThat(client.fetchPrice("AAPL")).isEqualTo(tick);
        verify(delegate, times(1)).fetchPrice("AAPL");
    }

    @Test
    void retriesTemporaryFailure() {
        when(delegate.fetchPrice("AAPL"))
                .thenThrow(new PriceFetchException("timeout", true, null))
                .thenReturn(tick);

        assertThat(client.fetchPrice("AAPL")).isEqualTo(tick);
        verify(delegate, times(2)).fetchPrice("AAPL");
    }

    @Test
    void givesUpAfterMaxAttempts() {
        when(delegate.fetchPrice("AAPL")).thenThrow(new PriceFetchException("timeout", true, null));

        assertThatThrownBy(() -> client.fetchPrice("AAPL")).isInstanceOf(PriceFetchException.class);
        verify(delegate, times(2)).fetchPrice("AAPL");
    }

    @Test
    void doesNotRetryPermanentFailureOrRateLimit() {
        when(delegate.fetchPrice("BAD")).thenThrow(new PriceFetchException("401", false, null));
        when(delegate.fetchPrice("AAPL")).thenThrow(new RateLimitExceededException("limit"));

        assertThatThrownBy(() -> client.fetchPrice("BAD")).isInstanceOf(PriceFetchException.class);
        assertThatThrownBy(() -> client.fetchPrice("AAPL")).isInstanceOf(RateLimitExceededException.class);
        verify(delegate, times(1)).fetchPrice("BAD");
        verify(delegate, times(1)).fetchPrice("AAPL");
    }

    @Test
    void rejectsZeroAttempts() {
        assertThatThrownBy(() -> new RetryingLoggingPriceClient(delegate, 0, Duration.ZERO))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
