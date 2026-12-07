package com.rv.stockalerts.notification.alert;

import com.rv.stockalerts.notification.messaging.AlertTriggeredEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AlertService {

    private static final Logger log = LoggerFactory.getLogger(AlertService.class);

    private final AlertRepository alertRepository;

    public AlertService(AlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    /**
     * Stores a triggered alert and logs it.
     */
    @Transactional
    public Alert store(AlertTriggeredEvent event) {
        if (event == null || event.ruleId() == null || isBlank(event.username()) || isBlank(event.symbol())
                || event.price() == null || event.triggeredAt() == null) {
            throw new IllegalArgumentException("Incomplete alert event: " + event);
        }
        Alert alert = new Alert(event.ruleId(), event.username(), event.symbol(), event.condition(),
                event.threshold(), event.price(), event.triggeredAt());
        Alert saved = alertRepository.save(alert);
        log.info("ALERT for {}: {} {} {} — price {} at {}", saved.getUsername(), saved.getSymbol(),
                saved.getCondition(), saved.getThreshold(), saved.getPrice(), saved.getTriggeredAt());
        return saved;
    }

    /**
     * Returns a user's alerts, newest first.
     */
    @Transactional(readOnly = true)
    public List<Alert> findByUsername(String username) {
        if (isBlank(username)) {
            throw new IllegalArgumentException("Username is required");
        }
        return alertRepository.findByUsernameOrderByTriggeredAtDesc(username);
    }

    /**
     * Dismisses (removes) an alert.
     */
    @Transactional
    public void dismiss(Long id) {
        if (!alertRepository.existsById(id)) {
            throw new AlertNotFoundException(id);
        }
        alertRepository.deleteById(id);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
