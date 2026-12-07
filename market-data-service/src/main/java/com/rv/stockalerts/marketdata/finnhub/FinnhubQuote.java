package com.rv.stockalerts.marketdata.finnhub;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/**
 * Finnhub's {@code /quote} response: {@code c} = current price, {@code pc} = previous close,
 * {@code t} = time in Unix seconds. Other fields are ignored.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record FinnhubQuote(BigDecimal c, BigDecimal pc, Long t) {
}
