package com.rv.stockalerts.marketdata.polling;

import com.rv.stockalerts.marketdata.messaging.PricePublisher;
import com.rv.stockalerts.marketdata.price.PriceClient;
import com.rv.stockalerts.marketdata.price.PriceFetchException;
import com.rv.stockalerts.marketdata.price.PriceTick;
import com.rv.stockalerts.marketdata.price.RateLimitExceededException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import java.util.List;

/**
 * Every polling interval (default 30 s), fetches the price of each symbol with an ACTIVE rule and publishes it (UC-6).
 */
@Component
public class PricePoller {

    private static final Logger log = LoggerFactory.getLogger(PricePoller.class);

    private final WatchlistClient watchlistClient;
    private final PriceClient priceClient;
    private final PricePublisher pricePublisher;

    public PricePoller(WatchlistClient watchlistClient, PriceClient priceClient, PricePublisher pricePublisher) {
        this.watchlistClient = watchlistClient;
        this.priceClient = priceClient;
        this.pricePublisher = pricePublisher;
    }

    /**
     * Runs one polling round.
     *
     * @return the number of prices published
     */
    @Scheduled(initialDelayString = "${polling.initial-delay:10s}", fixedDelayString = "${polling.interval:30s}")
    public int pollPrices() {
        List<String> symbols;
        try {
            symbols = watchlistClient.fetchActiveSymbols();
        } catch (RestClientException e) {
            log.warn("Could not get active symbols from the Watchlist Service, skipping this round: {}", e.getMessage());
            return 0;
        }
        if (symbols.isEmpty()) {
            log.debug("No symbols with active rules");
            return 0;
        }
        int published = 0;
        for (int i = 0; i < symbols.size(); i++) {
            String symbol = symbols.get(i);
            try {
                PriceTick tick = priceClient.fetchPrice(symbol);
                pricePublisher.publish(tick);
                published++;
            } catch (RateLimitExceededException e) {
                log.warn("{} — {} symbol(s) wait until the next round", e.getMessage(), symbols.size() - i);
                break;
            } catch (PriceFetchException e) {
                log.warn("Skipping {} this round: {}", symbol, e.getMessage());
            }
        }
        return published;
    }
}
