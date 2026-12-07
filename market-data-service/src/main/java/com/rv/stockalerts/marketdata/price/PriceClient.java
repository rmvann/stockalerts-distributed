package com.rv.stockalerts.marketdata.price;

/**
 * Fetches the current price of one symbol.
 */
public interface PriceClient {

    /**
     * @throws PriceFetchException if the price could not be fetched
     */
    PriceTick fetchPrice(String symbol);
}
