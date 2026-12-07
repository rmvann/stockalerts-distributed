package com.rv.stockalerts.marketdata.acceptance;

import com.rv.stockalerts.marketdata.messaging.PricePublisher;
import com.rv.stockalerts.marketdata.polling.WatchlistClient;
import com.rv.stockalerts.marketdata.price.PriceClient;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/**
 * The real poller with the price client mocked (tests never call Finnhub),
 * the Watchlist Service mocked and publishing mocked. The scheduled poll is pushed far into the future;
 * scenarios start a round themselves.
 */
@CucumberContextConfiguration
@SpringBootTest(properties = "polling.initial-delay=1h")
public class CucumberSpringConfiguration {

    @MockitoBean
    private PriceClient priceClient;

    @MockitoBean
    private WatchlistClient watchlistClient;

    @MockitoBean
    private PricePublisher pricePublisher;
}
