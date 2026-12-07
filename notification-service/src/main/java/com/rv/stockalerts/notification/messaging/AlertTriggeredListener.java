package com.rv.stockalerts.notification.messaging;

import com.rv.stockalerts.messaging.AlertTriggeredEvent;
import com.rv.stockalerts.messaging.BaseMessageListener;
import com.rv.stockalerts.notification.alert.AlertService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

// PATTERN: Observer (Publish-Subscribe) — subscribes to alert.triggered without knowing who published it
@Component
public class AlertTriggeredListener extends BaseMessageListener<AlertTriggeredEvent> {

    private final AlertService alertService;

    public AlertTriggeredListener(AlertService alertService) {
        this.alertService = alertService;
    }

    @RabbitListener(queues = RabbitConfig.ALERTS_QUEUE)
    public void receive(AlertTriggeredEvent event) {
        process(event);
    }

    @Override
    protected void handle(AlertTriggeredEvent event) {
        alertService.store(event);
    }
}
