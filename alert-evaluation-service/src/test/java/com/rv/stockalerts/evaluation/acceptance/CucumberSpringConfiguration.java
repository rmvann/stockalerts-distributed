package com.rv.stockalerts.evaluation.acceptance;

import com.rv.stockalerts.evaluation.messaging.AlertPublisher;
import com.rv.stockalerts.evaluation.rule.WatchlistClient;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/**
 * The real evaluation code (rule store, chain, strategies, listeners).
 * RabbitMQ publishing and the Watchlist Service are replaced by mocks; events are handed to the listeners directly.
 */
@CucumberContextConfiguration
@SpringBootTest(properties = "spring.rabbitmq.listener.simple.auto-startup=false")
public class CucumberSpringConfiguration {

    @MockitoBean
    private AlertPublisher alertPublisher;

    @MockitoBean
    private WatchlistClient watchlistClient;
}
