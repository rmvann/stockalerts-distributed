package com.rv.stockalerts.marketdata.polling;

import com.rv.stockalerts.marketdata.messaging.PricePublisher;
import com.rv.stockalerts.marketdata.price.PriceClient;
import com.rv.stockalerts.marketdata.price.PriceFetchException;
import com.rv.stockalerts.marketdata.price.PriceTick;
import com.rv.stockalerts.marketdata.price.RateLimitExceededException;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.ResourceAccessException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PricePollerTest {

    private final WatchlistClient watchlistClient = mock(WatchlistClient.class);
    private final PriceClient priceClient = mock(PriceClient.class);
    private final PricePublisher publisher = mock(PricePublisher.class);
    private final PricePoller poller = new PricePoller(watchlistClient, priceClient, publisher);

    private static PriceTick tick(String symbol) {
        return new PriceTick(symbol, BigDecimal.TEN, BigDecimal.ONE, Instant.now());
    }

    @Test
    void fetchesAndPublishesEachActiveSymbol() {
        when(watchlistClient.fetchActiveSymbols()).thenReturn(List.of("AAPL", "MSFT"));
        when(priceClient.fetchPrice("AAPL")).thenReturn(tick("AAPL"));
        when(priceClient.fetchPrice("MSFT")).thenReturn(tick("MSFT"));

        assertThat(poller.pollPrices()).isEqualTo(2);
        verify(publisher).publish(org.mockito.ArgumentMatchers.argThat(t -> t.symbol().equals("AAPL")));
        verify(publisher).publish(org.mockito.ArgumentMatchers.argThat(t -> t.symbol().equals("MSFT")));
    }

    @Test
    void makesNoRequestsWithoutActiveSymbols() {
        when(watchlistClient.fetchActiveSymbols()).thenReturn(List.of());

        assertThat(poller.pollPrices()).isZero();
        verifyNoInteractions(priceClient, publisher);
    }

    @Test
    void skipsRoundWhenWatchlistIsDown() {
        when(watchlistClient.fetchActiveSymbols()).thenThrow(new ResourceAccessException("connection refused"));

        assertThat(poller.pollPrices()).isZero();
        verifyNoInteractions(priceClient);
    }

    @Test
    void failingSymbolIsSkippedAndOthersContinue() {
        when(watchlistClient.fetchActiveSymbols()).thenReturn(List.of("BAD", "AAPL"));
        when(priceClient.fetchPrice("BAD")).thenThrow(new PriceFetchException("401", false, null));
        when(priceClient.fetchPrice("AAPL")).thenReturn(tick("AAPL"));

        assertThat(poller.pollPrices()).isEqualTo(1);
    }

    @Test
    void rateLimitStopsTheRound() {
        when(watchlistClient.fetchActiveSymbols()).thenReturn(List.of("AAPL", "MSFT", "TSLA"));
        when(priceClient.fetchPrice("AAPL")).thenReturn(tick("AAPL"));
        when(priceClient.fetchPrice("MSFT")).thenThrow(new RateLimitExceededException("limit"));

        assertThat(poller.pollPrices()).isEqualTo(1);
        verify(priceClient, never()).fetchPrice("TSLA");
    }
}
