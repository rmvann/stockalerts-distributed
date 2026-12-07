package com.rv.stockalerts.marketdata.acceptance;

import com.rv.stockalerts.marketdata.polling.PricePoller;
import com.rv.stockalerts.marketdata.polling.WatchlistClient;
import com.rv.stockalerts.marketdata.price.PriceClient;
import com.rv.stockalerts.marketdata.price.PriceTick;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * UC-6 Fetch Stock Prices. The rules live in the Watchlist Service, which answers
 * {@code GET /api/rules/active-symbols} with the symbols of ACTIVE rules; that answer is simulated here.
 */
public class FetchPricesSteps {

    @Autowired
    private PricePoller pricePoller;

    @Autowired
    private WatchlistClient watchlistClient;

    @Autowired
    private PriceClient priceClient;

    private final Map<String, String> ruleStatusBySymbol = new LinkedHashMap<>();

    @Before
    public void resetMocks() {
        reset(watchlistClient, priceClient);
        when(priceClient.fetchPrice(anyString())).thenAnswer(invocation ->
                new PriceTick(invocation.getArgument(0), new BigDecimal("100.00"), new BigDecimal("99.00"), Instant.now()));
    }

    @Given("a(n) {word} rule for {string}")
    public void aRuleFor(String status, String symbol) {
        ruleStatusBySymbol.put(symbol, status);
    }

    @When("prices are fetched")
    public void pricesAreFetched() {
        List<String> activeSymbols = ruleStatusBySymbol.entrySet().stream()
                .filter(entry -> entry.getValue().equals("ACTIVE"))
                .map(Map.Entry::getKey)
                .toList();
        when(watchlistClient.fetchActiveSymbols()).thenReturn(activeSymbols);
        pricePoller.pollPrices();
    }

    @Then("a price is requested for {string}")
    public void aPriceIsRequestedFor(String symbol) {
        verify(priceClient).fetchPrice(symbol);
    }

    @Then("no price is requested for {string}")
    public void noPriceIsRequestedFor(String symbol) {
        verify(priceClient, never()).fetchPrice(symbol);
    }
}
