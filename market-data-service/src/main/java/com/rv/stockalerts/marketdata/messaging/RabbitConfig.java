package com.rv.stockalerts.marketdata.messaging;

import com.rv.stockalerts.messaging.SharedMessagingConfig;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * This service only publishes, so it has no queues (and no message listener).
 * The exchange and JSON converter come from {@link SharedMessagingConfig}.
 */
@Configuration
@Import(SharedMessagingConfig.class)
public class RabbitConfig {
}
