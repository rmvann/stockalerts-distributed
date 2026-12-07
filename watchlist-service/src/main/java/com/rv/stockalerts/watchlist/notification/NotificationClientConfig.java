package com.rv.stockalerts.watchlist.notification;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class NotificationClientConfig {

    /**
     * RestClient for the Notification Service. Short timeouts keep the page fast when it is down (NFR-5).
     */
    @Bean
    public RestClient notificationRestClient(RestClient.Builder builder,
                                             @Value("${notification.base-url}") String baseUrl,
                                             @Value("${notification.timeout:2s}") Duration timeout) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(timeout);
        requestFactory.setReadTimeout(timeout);
        return builder.baseUrl(baseUrl).requestFactory(requestFactory).build();
    }
}
