package com.rv.stockalerts.evaluation.messaging;

import com.rv.stockalerts.evaluation.EvaluationService;
import com.rv.stockalerts.messaging.BaseMessageListener;
import com.rv.stockalerts.messaging.PriceUpdatedEvent;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

// PATTERN: Observer (Publish-Subscribe) — subscribes to price.updated
@Component
public class PriceUpdatedListener extends BaseMessageListener<PriceUpdatedEvent> {

    private final EvaluationService evaluationService;

    public PriceUpdatedListener(EvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    @RabbitListener(queues = RabbitConfig.PRICES_QUEUE)
    public void receive(PriceUpdatedEvent event) {
        process(event);
    }

    @Override
    protected void handle(PriceUpdatedEvent event) {
        evaluationService.evaluate(event);
    }
}
