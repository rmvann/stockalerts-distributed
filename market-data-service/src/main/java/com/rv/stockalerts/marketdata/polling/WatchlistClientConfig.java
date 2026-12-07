package com.rv.stockalerts.marketdata.polling;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class WatchlistClientConfig {

    @Bean
    public RestClient watchlistRestClient(RestClient.Builder builder,
                                          @Value("${watchlist.base-url}") String baseUrl) {
        return builder.clone().baseUrl(baseUrl).build();
    }
}
