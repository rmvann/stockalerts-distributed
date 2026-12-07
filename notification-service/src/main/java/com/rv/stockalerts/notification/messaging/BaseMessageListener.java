package com.rv.stockalerts.notification.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;

// PATTERN: Template Method — fixes the steps every RabbitMQ consumer follows (receive → handle → log errors); subclasses only implement handle()
public abstract class BaseMessageListener<T> {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    /**
     * The fixed algorithm. Subclasses call this from their {@code @RabbitListener} method.
     * A message that cannot be handled is logged and rejected so it is not redelivered forever.
     */
    public final void process(T message) {
        log.info("Received {}", message);
        try {
            handle(message);
        } catch (RuntimeException e) {
            log.error("Could not handle {}: {}", message, e.getMessage(), e);
            throw new AmqpRejectAndDontRequeueException("Could not handle message", e);
        }
    }

    /**
     * The step each listener fills in.
     */
    protected abstract void handle(T message);
}
