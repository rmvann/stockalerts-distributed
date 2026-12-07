package com.rv.stockalerts.watchlist.notification;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

/**
 * Calls the Notification Service's REST API ({@code /api/alerts}).
 */
@Component
public class NotificationClient {

    private final RestClient restClient;

    public NotificationClient(RestClient notificationRestClient) {
        this.restClient = notificationRestClient;
    }

    /**
     * Returns a user's alerts, newest first.
     *
     * @throws AlertsUnavailableException if the Notification Service cannot be reached
     */
    public List<AlertView> findAlerts(String username) {
        try {
            List<AlertView> alerts = restClient.get()
                    .uri(uri -> uri.path("/api/alerts").queryParam("username", username).build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<AlertView>>() { });
            return alerts == null ? List.of() : alerts;
        } catch (RestClientException e) {
            throw new AlertsUnavailableException("Alerts could not be loaded", e);
        }
    }

    /**
     * Dismisses an alert.
     *
     * @throws AlertsUnavailableException if the Notification Service cannot be reached or rejects the call
     */
    public void dismiss(Long alertId) {
        try {
            restClient.delete().uri("/api/alerts/{id}", alertId).retrieve().toBodilessEntity();
        } catch (RestClientException e) {
            throw new AlertsUnavailableException("Alert could not be dismissed", e);
        }
    }
}
